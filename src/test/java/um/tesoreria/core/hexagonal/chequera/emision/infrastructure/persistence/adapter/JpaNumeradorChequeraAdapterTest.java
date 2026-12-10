package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.persistence.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionOperations;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.emision.application.exception.EmisionException;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;
import um.tesoreria.core.model.ChequeraSerieControl;
import um.tesoreria.core.repository.ChequeraSerieControlRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Regresión del incidente del 10/12/2026: el alta de {@code chequera_serie_control} pasaba
 * {@code null} en {@code csc_fac_id_nueva}, {@code csc_tch_id_nueva} y {@code csc_chs_id_nueva},
 * columnas {@code NOT NULL} de la base. Toda emisión de chequera nueva fallaba con 1048 y el
 * {@code catch} de {@code DataIntegrityViolationException} la mostraba como
 * {@code CONFLICTO_NUMERACION}.
 */
@ExtendWith(MockitoExtension.class)
class JpaNumeradorChequeraAdapterTest {

    @Mock
    private ChequeraSerieControlRepository controlRepository;
    @Mock
    private ChequeraSerieService chequeraSerieService;

    private JpaNumeradorChequeraAdapter adapter;

    @BeforeEach
    void setUp() {
        // Sin transacción real: ejecuta el callback tal cual, para probar la lógica de reserva.
        TransactionOperations sinTransaccion = new TransactionOperations() {
            @Override
            public <T> T execute(TransactionCallback<T> action) {
                return action.doInTransaction((TransactionStatus) null);
            }
        };
        adapter = new JpaNumeradorChequeraAdapter(controlRepository, chequeraSerieService, sinTransaccion);
    }

    @Test
    void registraLaReservaConCeroEnLasColumnasNuevaQueSonNotNull() {
        when(controlRepository.findFirstByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(4, 1))
                .thenReturn(Optional.of(control(17344L)));
        when(chequeraSerieService.findAllByNumber(4, 17345L)).thenReturn(List.of());
        when(controlRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(4, 1, 17345L))
                .thenReturn(Optional.empty());
        when(controlRepository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(17345L, adapter.siguienteNumero(4, 1));

        ArgumentCaptor<ChequeraSerieControl> captor = ArgumentCaptor.forClass(ChequeraSerieControl.class);
        verify(controlRepository).saveAndFlush(captor.capture());
        ChequeraSerieControl reserva = captor.getValue();
        assertEquals(Integer.valueOf(4), reserva.getFacultadId());
        assertEquals(Integer.valueOf(1), reserva.getTipoChequeraId());
        assertEquals(Long.valueOf(17345L), reserva.getChequeraSerieId());
        assertEquals(Integer.valueOf(0), reserva.getFacultadIdNueva());
        assertEquals(Integer.valueOf(0), reserva.getTipoChequeraIdNueva());
        assertEquals(Long.valueOf(0L), reserva.getChequeraSerieIdNueva());
        assertEquals(Byte.valueOf((byte) 0), reserva.getReemplazada());
        assertEquals(Byte.valueOf((byte) 0), reserva.getEliminada());
    }

    @Test
    void saltaLosNumerosQueYaExistenEnSerieOEnControl() {
        when(controlRepository.findFirstByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(4, 1))
                .thenReturn(Optional.of(control(17344L)));
        // 17345 está en chequera_serie y 17346 en el control: el candidato debe ser 17347.
        when(chequeraSerieService.findAllByNumber(4, 17345L)).thenReturn(List.of(serie(1)));
        when(controlRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(4, 1, 17345L))
                .thenReturn(Optional.empty());
        when(chequeraSerieService.findAllByNumber(4, 17346L)).thenReturn(List.of());
        when(controlRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(4, 1, 17346L))
                .thenReturn(Optional.of(control(17346L)));
        when(chequeraSerieService.findAllByNumber(4, 17347L)).thenReturn(List.of());
        when(controlRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(4, 1, 17347L))
                .thenReturn(Optional.empty());
        when(controlRepository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals(17347L, adapter.siguienteNumero(4, 1));

        ArgumentCaptor<ChequeraSerieControl> captor = ArgumentCaptor.forClass(ChequeraSerieControl.class);
        verify(controlRepository).saveAndFlush(captor.capture());
        assertEquals(Long.valueOf(17347L), captor.getValue().getChequeraSerieId());
    }

    @Test
    void reintentaConElSiguienteNumeroCuandoOtroCircuitoLoTomaPrimero() {
        when(controlRepository.findFirstByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(4, 1))
                .thenReturn(Optional.of(control(17344L)), Optional.of(control(17345L)));
        when(chequeraSerieService.findAllByNumber(any(), any())).thenReturn(List.of());
        when(controlRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(any(), any(), any()))
                .thenReturn(Optional.empty());
        // Primer intento: 17345 lo reservó el legacy en el medio. Segundo intento: 17346 queda libre.
        doThrow(new DuplicateKeyException("Duplicate entry '4-1-17345'"))
                .doAnswer(invocation -> invocation.getArgument(0))
                .when(controlRepository).saveAndFlush(any());

        assertEquals(17346L, adapter.siguienteNumero(4, 1));

        verify(controlRepository, times(2)).saveAndFlush(any());
    }

    @Test
    void agotaLosIntentosYDevuelveConflictoDeNumeracionConElUltimoCandidato() {
        when(controlRepository.findFirstByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(4, 1))
                .thenReturn(Optional.of(control(17344L)));
        when(chequeraSerieService.findAllByNumber(any(), any())).thenReturn(List.of());
        when(controlRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(any(), any(), any()))
                .thenReturn(Optional.empty());
        doThrow(new DuplicateKeyException("Duplicate entry"))
                .when(controlRepository).saveAndFlush(any());

        EmisionException exception = assertThrows(EmisionException.class, () -> adapter.siguienteNumero(4, 1));

        assertEquals(ReglasEmision.CONFLICTO_NUMERACION, exception.getCodigo());
        assertTrue(exception.getMessage().contains("17345"));
        verify(controlRepository, times(JpaNumeradorChequeraAdapter.MAX_INTENTOS)).saveAndFlush(any());
    }

    @Test
    void noDisfrazaOtrosErroresDeIntegridadComoConflictoDeNumeracion() {
        when(controlRepository.findFirstByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(4, 1))
                .thenReturn(Optional.of(control(17344L)));
        when(chequeraSerieService.findAllByNumber(any(), any())).thenReturn(List.of());
        when(controlRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(any(), any(), any()))
                .thenReturn(Optional.empty());
        // El 1048 de las columnas NOT NULL no es una carrera: debe propagarse como error real.
        doAnswer(invocation -> {
            throw new DataIntegrityViolationException("Column 'csc_fac_id_nueva' cannot be null");
        }).when(controlRepository).saveAndFlush(any());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> adapter.siguienteNumero(4, 1));

        assertFalse(exception instanceof EmisionException);
        assertTrue(exception.getMessage().contains("17345"));
        verify(controlRepository, times(1)).saveAndFlush(any());
    }

    private static ChequeraSerieControl control(Long numero) {
        return new ChequeraSerieControl(1L, 4, 1, numero, (byte) 0, 0, 0, 0L, (byte) 0);
    }

    private static ChequeraSerie serie(Integer tipoChequeraId) {
        return ChequeraSerie.builder()
                .facultadId(4)
                .tipoChequeraId(tipoChequeraId)
                .build();
    }
}
