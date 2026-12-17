package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception.EnvioFacturacionException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.ResumenEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out.EnvioFacturacionRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnvioFacturacionServiceTest {

    private static final Instant AHORA = Instant.parse("2026-12-17T08:00:00Z");
    private static final OffsetDateTime AHORA_UTC = OffsetDateTime.parse("2026-12-17T08:00:00Z");

    private final EnvioFacturacionRepository repository = mock(EnvioFacturacionRepository.class);
    private final FacturacionElectronicaDataPort dataPort = mock(FacturacionElectronicaDataPort.class);
    private final SedeAccessPort sedeAccessPort = mock(SedeAccessPort.class);

    private final Clock clock = Clock.fixed(AHORA, ZoneId.of("America/Argentina/Buenos_Aires"));
    private final EnvioFacturacionService service =
            new EnvioFacturacionService(repository, dataPort, sedeAccessPort, clock);

    @BeforeEach
    void setUp() {
        // Los mocks se recrean por instancia de test (JUnit crea una instancia nueva).
    }

    @Test
    void reclamaConDefaultsDeLoteYLease() {
        when(repository.reclamar(50, 300L, AHORA_UTC))
                .thenReturn(List.of(EnvioFacturacion.builder()
                        .facturacionElectronicaId(12L)
                        .estado(EstadoEnvioFacturacion.ENVIANDO)
                        .intentos(1)
                        .leaseToken("token")
                        .build()));

        List<EnvioFacturacion> result = service.reclamar(null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLeaseToken()).isEqualTo("token");
        verify(repository).reclamar(50, 300L, AHORA_UTC);
    }

    @Test
    void rechazaLoteYLeaseFueraDeRango() {
        assertThatThrownBy(() -> service.reclamar(0, 300L))
                .isInstanceOf(EnvioFacturacionException.class)
                .hasMessageContaining("lote");
        assertThatThrownBy(() -> service.reclamar(501, 300L))
                .isInstanceOf(EnvioFacturacionException.class)
                .hasMessageContaining("lote");
        assertThatThrownBy(() -> service.reclamar(10, 0L))
                .isInstanceOf(EnvioFacturacionException.class)
                .hasMessageContaining("lease");
        verifyNoInteractions(repository);
    }

    @Test
    void registraResultadoExitosoYNormalizaCodigoYMensaje() {
        var expected = EnvioFacturacion.builder()
                .facturacionElectronicaId(12L)
                .estado(EstadoEnvioFacturacion.ENVIADA)
                .intentos(1)
                .enviadoAt(AHORA_UTC)
                .build();
        when(repository.registrarResultado(12L, "token", EstadoEnvioFacturacion.ENVIADA,
                null, null, null, AHORA_UTC)).thenReturn(expected);

        EnvioFacturacion result = service.registrarResultado(12L, "token",
                EstadoEnvioFacturacion.ENVIADA, "   ", "   ", null);

        assertThat(result.getEstado()).isEqualTo(EstadoEnvioFacturacion.ENVIADA);
        verify(repository).registrarResultado(12L, "token", EstadoEnvioFacturacion.ENVIADA,
                null, null, null, AHORA_UTC);
    }

    @Test
    void registraErrorTransitorioConProximoIntento() {
        OffsetDateTime proximo = AHORA_UTC.plusMinutes(5);
        when(repository.registrarResultado(eq(12L), eq("token"),
                eq(EstadoEnvioFacturacion.ERROR_TRANSITORIO), eq("SMTP_ERROR"),
                eq("timeout"), eq(proximo), eq(AHORA_UTC)))
                .thenReturn(EnvioFacturacion.builder().build());

        service.registrarResultado(12L, "token", EstadoEnvioFacturacion.ERROR_TRANSITORIO,
                "SMTP_ERROR", "timeout", proximo);

        verify(repository).registrarResultado(12L, "token", EstadoEnvioFacturacion.ERROR_TRANSITORIO,
                "SMTP_ERROR", "timeout", proximo, AHORA_UTC);
    }

    @Test
    void rechazaResultadoSinTokenEstadoValidoOProximoIntento() {
        assertThatThrownBy(() -> service.registrarResultado(12L, " ", EstadoEnvioFacturacion.ENVIADA,
                null, null, null)).isInstanceOf(EnvioFacturacionException.class).hasMessageContaining("token");
        assertThatThrownBy(() -> service.registrarResultado(12L, "token", null,
                null, null, null)).isInstanceOf(EnvioFacturacionException.class).hasMessageContaining("estado");
        assertThatThrownBy(() -> service.registrarResultado(12L, "token", EstadoEnvioFacturacion.PENDIENTE,
                null, null, null)).isInstanceOf(EnvioFacturacionException.class).hasMessageContaining("Estado");
        assertThatThrownBy(() -> service.registrarResultado(12L, "token", EstadoEnvioFacturacion.ERROR_TRANSITORIO,
                "code", "msg", null)).isInstanceOf(EnvioFacturacionException.class).hasMessageContaining("próximo");
        verifyNoInteractions(repository);
    }

    @Test
    void reenvioValidaSedeYEncolaPrioritario() {
        when(dataPort.findChequeraDeRecibo(12L)).thenReturn(Optional.of(DatosChequera.builder()
                .facultadId(1).tipoChequeraId(2).chequeraSerieId(100L).build()));
        var reenviado = EnvioFacturacion.builder()
                .facturacionElectronicaId(12L)
                .estado(EstadoEnvioFacturacion.PENDIENTE)
                .prioridad(1)
                .build();
        when(repository.reenviar(12L, AHORA_UTC)).thenReturn(reenviado);

        EnvioFacturacion result = service.reenviar(5L, 12L);

        verify(sedeAccessPort).validarChequera(5L, 1, 2, 100L);
        assertThat(result.getPrioridad()).isEqualTo(1);
        verify(repository).reenviar(12L, AHORA_UTC);
    }

    @Test
    void reenvioInexistenteLanzaNotFoundSinValidarSede() {
        when(dataPort.findChequeraDeRecibo(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reenviar(5L, 99L))
                .isInstanceOf(FacturacionElectronicaChequeraNotFoundException.class);
        verifyNoInteractions(sedeAccessPort, repository);
    }

    @Test
    void resumenExigeAlcanceGlobal() {
        var resumen = ResumenEnvioFacturacion.builder().total(3).pendientes(1).enviadas(2).build();
        when(repository.resumen()).thenReturn(resumen);

        assertThat(service.resumen(5L).getTotal()).isEqualTo(3);

        verify(sedeAccessPort).validarAlcanceGlobal(5L);
        verify(repository).resumen();
    }
}
