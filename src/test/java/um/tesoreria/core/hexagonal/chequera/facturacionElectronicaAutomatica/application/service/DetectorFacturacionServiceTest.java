package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.TrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.PagoFacturableRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.TrabajoFacturacionRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DetectorFacturacionServiceTest {

    @Mock TrabajoFacturacionRepository trabajos;
    @Mock PagoFacturableRepository pagos;

    private FacturacionElectronicaAutomaticaProperties properties;
    private DetectorFacturacionService service;

    @BeforeEach
    void setUp() {
        properties = new FacturacionElectronicaAutomaticaProperties();
        properties.setDiasDeteccion(7);
        properties.setDiasReconciliacion(90);
        properties.setLoteWorker(100);
        properties.setTipoPagoMinimo(2);
        Clock clock = Clock.fixed(Instant.parse("2026-12-15T12:00:00Z"), ZoneId.of("America/Argentina/Buenos_Aires"));
        service = new DetectorFacturacionService(trabajos, pagos, properties, clock);
    }

    @Test
    void encolaSoloLosCandidatosQueNoTienenTrabajo() {
        when(pagos.findCandidatos(any(), any(), eq(2), any(), any(Integer.class)))
                .thenReturn(List.of(10L, 11L, 12L))
                .thenReturn(List.of());
        when(trabajos.existsByChequeraPagoId(10L)).thenReturn(false);
        when(trabajos.existsByChequeraPagoId(11L)).thenReturn(true);
        when(trabajos.existsByChequeraPagoId(12L)).thenReturn(false);
        when(trabajos.save(any())).thenAnswer(inv -> inv.getArgument(0));

        int creados = service.detectarVentana(OffsetDateTime.parse("2026-12-08T00:00:00Z"),
                OffsetDateTime.parse("2026-12-16T00:00:00Z"), 10);

        assertThat(creados).isEqualTo(2);
        ArgumentCaptor<TrabajoFacturacion> captor = ArgumentCaptor.forClass(TrabajoFacturacion.class);
        verify(trabajos, times(2)).save(captor.capture());
        assertThat(captor.getAllValues()).extracting(TrabajoFacturacion::getChequeraPagoId)
                .containsExactly(10L, 12L);
        assertThat(captor.getAllValues()).allSatisfy(t -> {
            assertThat(t.getEstado()).isEqualTo(EstadoTrabajoFacturacion.PENDIENTE);
            assertThat(t.getProximoIntento()).isEqualTo(OffsetDateTime.parse("2026-12-15T12:00:00Z"));
        });
    }

    @Test
    void respetaElLimiteYNoSiguePaginas() {
        when(pagos.findCandidatos(any(), any(), eq(2), any(), anyInt()))
                .thenReturn(List.of(1L, 2L));
        when(trabajos.existsByChequeraPagoId(any())).thenReturn(false);
        when(trabajos.save(any())).thenAnswer(inv -> inv.getArgument(0));

        int creados = service.detectarVentana(OffsetDateTime.now(ZoneOffset.UTC),
                OffsetDateTime.now(ZoneOffset.UTC).plusDays(1), 1);

        assertThat(creados).isEqualTo(1);
        verify(trabajos, times(1)).save(any());
    }

    @Test
    void backfillValidaRangoYUsaLimite() {
        assertThatThrownBy(() -> service.backfill(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 1), 5))
                .isInstanceOf(IllegalArgumentException.class);
        verify(trabajos, never()).save(any());

        when(pagos.findCandidatos(any(), any(), eq(2), any(), eq(5))).thenReturn(List.of(100L));
        when(trabajos.existsByChequeraPagoId(100L)).thenReturn(false);
        when(trabajos.save(any())).thenAnswer(inv -> inv.getArgument(0));

        int creados = service.backfill(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15), 5);

        assertThat(creados).isEqualTo(1);
    }
}
