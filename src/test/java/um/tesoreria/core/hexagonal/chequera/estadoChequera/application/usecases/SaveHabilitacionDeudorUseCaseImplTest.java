package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.HabilitacionDeudorException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ChequeraSerieEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudorSolicitud;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionTesoreriaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionTesoreriaSolicitud;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.EstadoChequeraGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SaveHabilitacionDeudorUseCaseImplTest {

    private static final Integer FACULTAD_ID = 1;
    private static final Integer TIPO_CHEQUERA_ID = 2;
    private static final Long CHEQUERA_SERIE_ID = 100L;
    private static final BigDecimal PERSONA_ID = new BigDecimal("1001");

    private final EstadoChequeraGateway gateway = mock(EstadoChequeraGateway.class);
    private final SaveHabilitacionDeudorUseCaseImpl useCase = new SaveHabilitacionDeudorUseCaseImpl(gateway);

    @BeforeEach
    void setUp() {
        when(gateway.findSerie(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(ChequeraSerieEstado.builder()
                        .facultadId(FACULTAD_ID)
                        .tipoChequeraId(TIPO_CHEQUERA_ID)
                        .chequeraSerieId(CHEQUERA_SERIE_ID)
                        .personaId(PERSONA_ID)
                        .documentoId(2)
                        .build()));
    }

    @Test
    void calculaLaDeudaYEnviaElEstadoALaFacultad() {
        when(gateway.calcularDeuda(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(new BigDecimal("1500.50"));
        when(gateway.saveHabilitacion(any(HabilitacionTesoreriaSolicitud.class)))
                .thenReturn(HabilitacionTesoreriaEstado.builder()
                        .tesoreriaEstadoId(10L)
                        .manual((byte) 1)
                        .observaciones("autorizado")
                        .fechaTope(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                        .build());

        HabilitacionDeudor result = useCase.save(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new HabilitacionDeudorSolicitud(true, LocalDate.of(2026, 12, 31), "  autorizado  "));

        assertThat(result.existe()).isTrue();
        assertThat(result.tesoreriaEstadoId()).isEqualTo(10L);
        assertThat(result.deudaActual()).isEqualByComparingTo("1500.50");
        assertThat(result.manual()).isTrue();
        assertThat(result.fechaTope()).isEqualTo(LocalDate.of(2026, 12, 31));
        assertThat(result.observaciones()).isEqualTo("autorizado");

        ArgumentCaptor<HabilitacionTesoreriaSolicitud> captor =
                ArgumentCaptor.forClass(HabilitacionTesoreriaSolicitud.class);
        verify(gateway).saveHabilitacion(captor.capture());
        assertThat(captor.getValue().getFacultadId()).isEqualTo(FACULTAD_ID);
        assertThat(captor.getValue().getPersonaId()).isEqualByComparingTo(PERSONA_ID);
        assertThat(captor.getValue().getDocumentoId()).isEqualTo(2);
        assertThat(captor.getValue().getDeuda()).isEqualByComparingTo("1500.50");
        assertThat(captor.getValue().getManual()).isEqualTo((byte) 1);
        assertThat(captor.getValue().getObservaciones()).isEqualTo("autorizado");
        assertThat(captor.getValue().getFechaTope()).isEqualTo(OffsetDateTime.parse("2026-12-31T00:00:00Z"));
    }

    @Test
    void guardaManualCeroAlDeshabilitar() {
        when(gateway.calcularDeuda(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(new BigDecimal("1500.50"));
        when(gateway.saveHabilitacion(any(HabilitacionTesoreriaSolicitud.class)))
                .thenReturn(HabilitacionTesoreriaEstado.builder()
                        .tesoreriaEstadoId(10L)
                        .manual((byte) 0)
                        .observaciones("se quita")
                        .fechaTope(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                        .build());

        HabilitacionDeudor result = useCase.save(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new HabilitacionDeudorSolicitud(false, LocalDate.of(2026, 12, 31), "se quita"));

        assertThat(result.manual()).isFalse();
    }

    @Test
    void rechazaObservacionesVaciasSinLlamarALaFacultad() {
        assertThatThrownBy(() -> useCase.save(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new HabilitacionDeudorSolicitud(true, LocalDate.of(2026, 12, 31), "  ")))
                .isInstanceOf(HabilitacionDeudorException.class)
                .hasMessageContaining("OBSERVACIONES");
        verify(gateway, never()).calcularDeuda(any(), any(), any());
        verify(gateway, never()).saveHabilitacion(any());
    }

    @Test
    void rechazaFechaNula() {
        assertThatThrownBy(() -> useCase.save(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new HabilitacionDeudorSolicitud(true, null, "observación")))
                .isInstanceOf(HabilitacionDeudorException.class)
                .hasMessageContaining("Fecha");
        verify(gateway, never()).saveHabilitacion(any());
    }
}
