package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.persistence.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionOperations;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.emision.application.exception.EmisionException;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieControl;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.ChequeraSerieControlUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByNumberUseCase;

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
    private ChequeraSerieControlUseCase chequeraSerieControlUseCase;
    @Mock
    private GetChequeraSerieByNumberUseCase getChequeraSerieByNumberUseCase;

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
        adapter = new JpaNumeradorChequeraAdapter(chequeraSerieControlUseCase, getChequeraSerieByNumberUseCase, sinTransaccion);
    }

    @Test
    void registraLaReservaConCeroEnLasColumnasNuevaQueSonNotNull() {
        when(chequeraSerieControlUseCase.findLastChequeraSerieIdForUpdate(4, 1))
                .thenReturn(Optional.of(17344L));
        when(getChequeraSerieByNumberUseCase.getAllByNumber(4, 17345L)).thenReturn(List.of());
        when(chequeraSerieControlUseCase.existsByUnique(4, 1, 17345L))
                .thenReturn(false);
        when(chequeraSerieControlUseCase.createReservation(any(), any(), any())).thenAnswer(invocation -> control(invocation.getArgument(2)));

        assertEquals(17345L, adapter.siguienteNumero(4, 1));

        verify(chequeraSerieControlUseCase).createReservation(4, 1, 17345L);
    }

    @Test
    void saltaLosNumerosQueYaExistenEnSerieOEnControl() {
        when(chequeraSerieControlUseCase.findLastChequeraSerieIdForUpdate(4, 1))
                .thenReturn(Optional.of(17344L));
        // 17345 está en chequera_serie y 17346 en el control: el candidato debe ser 17347.
        when(getChequeraSerieByNumberUseCase.getAllByNumber(4, 17345L)).thenReturn(List.of(serie(1)));
        when(chequeraSerieControlUseCase.existsByUnique(4, 1, 17345L))
                .thenReturn(false);
        when(getChequeraSerieByNumberUseCase.getAllByNumber(4, 17346L)).thenReturn(List.of());
        when(chequeraSerieControlUseCase.existsByUnique(4, 1, 17346L))
                .thenReturn(true);
        when(getChequeraSerieByNumberUseCase.getAllByNumber(4, 17347L)).thenReturn(List.of());
        when(chequeraSerieControlUseCase.existsByUnique(4, 1, 17347L))
                .thenReturn(false);
        when(chequeraSerieControlUseCase.createReservation(any(), any(), any())).thenAnswer(invocation -> control(invocation.getArgument(2)));

        assertEquals(17347L, adapter.siguienteNumero(4, 1));

        verify(chequeraSerieControlUseCase).createReservation(4, 1, 17347L);
    }

    @Test
    void reintentaConElSiguienteNumeroCuandoOtroCircuitoLoTomaPrimero() {
        when(chequeraSerieControlUseCase.findLastChequeraSerieIdForUpdate(4, 1))
                .thenReturn(Optional.of(17344L), Optional.of(17345L));
        when(getChequeraSerieByNumberUseCase.getAllByNumber(any(), any())).thenReturn(List.of());
        when(chequeraSerieControlUseCase.existsByUnique(any(), any(), any()))
                .thenReturn(false);
        // Primer intento: 17345 lo reservó el legacy en el medio. Segundo intento: 17346 queda libre.
        doThrow(new DuplicateKeyException("Duplicate entry '4-1-17345'"))
                .doAnswer(invocation -> control(17346L))
                .when(chequeraSerieControlUseCase).createReservation(any(), any(), any());

        assertEquals(17346L, adapter.siguienteNumero(4, 1));

        verify(chequeraSerieControlUseCase, times(2)).createReservation(any(), any(), any());
    }

    @Test
    void agotaLosIntentosYDevuelveConflictoDeNumeracionConElUltimoCandidato() {
        when(chequeraSerieControlUseCase.findLastChequeraSerieIdForUpdate(4, 1))
                .thenReturn(Optional.of(17344L));
        when(getChequeraSerieByNumberUseCase.getAllByNumber(any(), any())).thenReturn(List.of());
        when(chequeraSerieControlUseCase.existsByUnique(any(), any(), any()))
                .thenReturn(false);
        doThrow(new DuplicateKeyException("Duplicate entry"))
                .when(chequeraSerieControlUseCase).createReservation(any(), any(), any());

        EmisionException exception = assertThrows(EmisionException.class, () -> adapter.siguienteNumero(4, 1));

        assertEquals(ReglasEmision.CONFLICTO_NUMERACION, exception.getCodigo());
        assertTrue(exception.getMessage().contains("17345"));
        verify(chequeraSerieControlUseCase, times(JpaNumeradorChequeraAdapter.MAX_INTENTOS)).createReservation(any(), any(), any());
    }

    @Test
    void noDisfrazaOtrosErroresDeIntegridadComoConflictoDeNumeracion() {
        when(chequeraSerieControlUseCase.findLastChequeraSerieIdForUpdate(4, 1))
                .thenReturn(Optional.of(17344L));
        when(getChequeraSerieByNumberUseCase.getAllByNumber(any(), any())).thenReturn(List.of());
        when(chequeraSerieControlUseCase.existsByUnique(any(), any(), any()))
                .thenReturn(false);
        // El 1048 de las columnas NOT NULL no es una carrera: debe propagarse como error real.
        doAnswer(invocation -> {
            throw new DataIntegrityViolationException("Column 'csc_fac_id_nueva' cannot be null");
        }).when(chequeraSerieControlUseCase).createReservation(any(), any(), any());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> adapter.siguienteNumero(4, 1));

        assertFalse(exception instanceof EmisionException);
        assertTrue(exception.getMessage().contains("17345"));
        verify(chequeraSerieControlUseCase, times(1)).createReservation(any(), any(), any());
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
