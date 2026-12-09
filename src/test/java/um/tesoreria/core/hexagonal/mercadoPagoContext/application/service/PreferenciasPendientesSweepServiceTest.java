package um.tesoreria.core.hexagonal.mercadoPagoContext.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ConsistenciaContexto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.EstadoConsistencia;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.VerificarConsistenciaCuotaUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreferenciasPendientesSweepServiceTest {

    @Mock
    private MercadoPagoContextRepository contextoRepository;

    @Mock
    private VerificarConsistenciaCuotaUseCase verificarConsistenciaCuotaUseCase;

    private final PreferenciasPendientesProperties properties = new PreferenciasPendientesProperties();

    @BeforeEach
    void setUp() {
        properties.setThrottleMs(0);
    }

    private PreferenciasPendientesSweepService service() {
        return new PreferenciasPendientesSweepService(
                contextoRepository, verificarConsistenciaCuotaUseCase, properties);
    }

    @Test
    void colaVaciaTerminaSinProcesar() {
        when(contextoRepository.findPendientesCambio(0L, 200)).thenReturn(List.of());

        var resumen = service().ejecutar(false);

        assertThat(resumen.procesadas()).isZero();
        assertThat(resumen.motivoCorte()).isEqualTo("FIN");
    }

    @Test
    void cuentaCreadasActualizadasYConsistentes() {
        when(contextoRepository.findPendientesCambio(0L, 200)).thenReturn(List.of(
                contexto(1L, 11L), contexto(2L, 12L), contexto(3L, 13L)));
        when(verificarConsistenciaCuotaUseCase.verificar(11L, false, true))
                .thenReturn(resultado(EstadoConsistencia.CREADO));
        when(verificarConsistenciaCuotaUseCase.verificar(12L, false, true))
                .thenReturn(resultado(EstadoConsistencia.ACTUALIZADO));
        when(verificarConsistenciaCuotaUseCase.verificar(13L, false, true))
                .thenReturn(resultado(EstadoConsistencia.CONSISTENTE));

        var resumen = service().ejecutar(false);

        assertThat(resumen.procesadas()).isEqualTo(3);
        assertThat(resumen.creadas()).isEqualTo(1);
        assertThat(resumen.actualizadas()).isEqualTo(1);
        assertThat(resumen.consistentes()).isEqualTo(1);
        assertThat(resumen.errores()).isZero();
        assertThat(resumen.motivoCorte()).isEqualTo("FIN");
    }

    @Test
    void erroresConsecutivosCortanLaCorrida() {
        properties.setMaxErroresConsecutivos(1);
        when(contextoRepository.findPendientesCambio(0L, 200)).thenReturn(List.of(
                contexto(1L, 11L), contexto(2L, 12L)));
        when(verificarConsistenciaCuotaUseCase.verificar(11L, false, true))
                .thenReturn(resultado(EstadoConsistencia.ERROR));

        var resumen = service().ejecutar(false);

        assertThat(resumen.procesadas()).isEqualTo(1);
        assertThat(resumen.errores()).isEqualTo(1);
        assertThat(resumen.motivoCorte()).isEqualTo("ERRORES");
        verify(verificarConsistenciaCuotaUseCase, never()).verificar(12L, false, true);
    }

    @Test
    void unaPreferenciaNoEncontradaNoCortaLaCorrida() {
        properties.setMaxErroresConsecutivos(1);
        when(contextoRepository.findPendientesCambio(0L, 200)).thenReturn(List.of(
                contexto(1L, 11L), contexto(2L, 12L)));
        when(verificarConsistenciaCuotaUseCase.verificar(11L, false, true))
                .thenReturn(resultado(EstadoConsistencia.PREFERENCIA_NO_ENCONTRADA));
        when(verificarConsistenciaCuotaUseCase.verificar(12L, false, true))
                .thenReturn(resultado(EstadoConsistencia.ACTUALIZADO));

        var resumen = service().ejecutar(false);

        assertThat(resumen.procesadas()).isEqualTo(2);
        assertThat(resumen.errores()).isEqualTo(1);
        assertThat(resumen.actualizadas()).isEqualTo(1);
        assertThat(resumen.motivoCorte()).isEqualTo("FIN");
    }

    @Test
    void elMaximoPorCorridaCortaLaCorrida() {
        properties.setMaxPorCorrida(1);
        when(contextoRepository.findPendientesCambio(0L, 200)).thenReturn(List.of(
                contexto(1L, 11L), contexto(2L, 12L)));
        when(verificarConsistenciaCuotaUseCase.verificar(11L, false, true))
                .thenReturn(resultado(EstadoConsistencia.ACTUALIZADO));

        var resumen = service().ejecutar(false);

        assertThat(resumen.procesadas()).isEqualTo(1);
        assertThat(resumen.motivoCorte()).isEqualTo("MAXIMO");
        verify(verificarConsistenciaCuotaUseCase, never()).verificar(12L, false, true);
    }

    @Test
    void elPresupuestoDeTiempoCortaLaCorrida() {
        properties.setTimeoutMs(1);
        when(contextoRepository.findPendientesCambio(0L, 200)).thenReturn(List.of(
                contexto(1L, 11L), contexto(2L, 12L)));
        when(verificarConsistenciaCuotaUseCase.verificar(11L, false, true)).thenAnswer(invocation -> {
            Thread.sleep(10);
            return resultado(EstadoConsistencia.ACTUALIZADO);
        });

        var resumen = service().ejecutar(false);

        assertThat(resumen.procesadas()).isEqualTo(1);
        assertThat(resumen.motivoCorte()).isEqualTo("TIEMPO");
        verify(verificarConsistenciaCuotaUseCase, never()).verificar(12L, false, true);
    }

    @Test
    void unaExcepcionCuentaComoError() {
        when(contextoRepository.findPendientesCambio(0L, 200)).thenReturn(List.of(contexto(1L, 11L)));
        when(verificarConsistenciaCuotaUseCase.verificar(11L, false, true))
                .thenThrow(new IllegalStateException("MP caido"));

        var resumen = service().ejecutar(false);

        assertThat(resumen.procesadas()).isEqualTo(1);
        assertThat(resumen.errores()).isEqualTo(1);
    }

    @Test
    void dryRunPropagaLaBandera() {
        when(contextoRepository.findPendientesCambio(0L, 200)).thenReturn(List.of(contexto(1L, 11L)));
        when(verificarConsistenciaCuotaUseCase.verificar(11L, true, true))
                .thenReturn(resultado(EstadoConsistencia.INCONSISTENTE));

        var resumen = service().ejecutar(true);

        assertThat(resumen.dryRun()).isTrue();
        assertThat(resumen.omitidas()).isEqualTo(1);
        verify(verificarConsistenciaCuotaUseCase).verificar(11L, true, true);
    }

    @Test
    void cuentaPendientesDelegaEnElRepositorio() {
        when(contextoRepository.countPendientesCambio()).thenReturn(7L);

        assertThat(service().pendientes()).isEqualTo(7L);
    }

    private MercadoPagoContext contexto(Long contextoId, Long cuotaId) {
        return MercadoPagoContext.builder()
                .mercadoPagoContextId(contextoId)
                .chequeraCuotaId(cuotaId)
                .activo((byte) 1)
                .changed((byte) 1)
                .build();
    }

    private ConsistenciaContexto resultado(EstadoConsistencia estado) {
        return ConsistenciaContexto.builder()
                .estado(estado)
                .build();
    }

}
