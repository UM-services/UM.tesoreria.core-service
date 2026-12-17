package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception.EnvioFacturacionConflictException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out.EnvioFacturacionRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.repository.JpaEnvioFacturacionRepository;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class EnvioFacturacionRepositoryAdapterTest {

    private static final OffsetDateTime AHORA = OffsetDateTime.parse("2026-12-17T08:00:00Z");

    @Autowired
    private EnvioFacturacionRepository repository;
    @Autowired
    private JpaEnvioFacturacionRepository jpa;

    @Test
    void creaPendientesIdempotenteYReclamaPorPrioridadYFifo() {
        repository.crearPendientes(List.of(990003L, 990001L, 990002L, 990003L));
        repository.crearPendientes(List.of(990001L));

        assertThat(jpa.count()).isEqualTo(3);
        assertThat(jpa.findById(990001L).orElseThrow().getEstado()).isEqualTo(EstadoEnvioFacturacion.PENDIENTE);
        assertThat(jpa.findById(990001L).orElseThrow().getCreated()).isNotNull();

        repository.reenviar(990002L, AHORA);
        assertThat(repository.findByFacturacionElectronicaIds(List.of(990002L)))
                .singleElement()
                .satisfies(envio -> {
                    assertThat(envio.getPrioridad()).isEqualTo(1);
                    assertThat(envio.getProximoIntento()).isEqualTo(AHORA);
                });

        List<EnvioFacturacion> lote = repository.reclamar(2, 300, AHORA);
        assertThat(lote).extracting(EnvioFacturacion::getFacturacionElectronicaId)
                .containsExactly(990002L, 990001L);
        assertThat(lote).allSatisfy(envio -> {
            assertThat(envio.getEstado()).isEqualTo(EstadoEnvioFacturacion.ENVIANDO);
            assertThat(envio.getIntentos()).isEqualTo(1);
            assertThat(envio.getLeaseToken()).isNotBlank();
            assertThat(envio.getLeaseHasta()).isEqualTo(AHORA.plusSeconds(300));
            assertThat(envio.getPrioridad()).isZero();
        });

        List<EnvioFacturacion> siguiente = repository.reclamar(2, 300, AHORA.plusSeconds(1));
        assertThat(siguiente).extracting(EnvioFacturacion::getFacturacionElectronicaId)
                .containsExactly(990003L);

        List<EnvioFacturacion> vencidos = repository.reclamar(2, 300, AHORA.plusSeconds(301));
        assertThat(vencidos).hasSize(2);
        assertThat(vencidos).allSatisfy(envio -> {
            assertThat(envio.getIntentos()).isEqualTo(2);
            assertThat(envio.getEstado()).isEqualTo(EstadoEnvioFacturacion.ENVIANDO);
        });
    }

    @Test
    void registraResultadoExigeTokenVigenteYRespetaBackoff() {
        repository.crearPendientes(List.of(990010L));
        EnvioFacturacion reclamado = repository.reclamar(1, 300, AHORA).get(0);
        String token = reclamado.getLeaseToken();

        assertThatThrownBy(() -> repository.registrarResultado(990010L, "otro-token",
                EstadoEnvioFacturacion.ENVIADA, null, null, null, AHORA))
                .isInstanceOf(EnvioFacturacionConflictException.class);

        OffsetDateTime proximo = AHORA.plusMinutes(5);
        EnvioFacturacion transitorio = repository.registrarResultado(990010L, token,
                EstadoEnvioFacturacion.ERROR_TRANSITORIO, "SMTP_ERROR", "timeout", proximo, AHORA);
        assertThat(transitorio.getEstado()).isEqualTo(EstadoEnvioFacturacion.ERROR_TRANSITORIO);
        assertThat(transitorio.getErrorCodigo()).isEqualTo("SMTP_ERROR");
        assertThat(transitorio.getProximoIntento()).isEqualTo(proximo);
        assertThat(transitorio.getLeaseToken()).isNull();
        assertThat(repository.reclamar(1, 300, AHORA.plusMinutes(4))).isEmpty();

        EnvioFacturacion reintento = repository.reclamar(1, 300, proximo).get(0);
        assertThat(reintento.getIntentos()).isEqualTo(2);
        EnvioFacturacion enviado = repository.registrarResultado(990010L, reintento.getLeaseToken(),
                EstadoEnvioFacturacion.ENVIADA, null, null, null, proximo.plusSeconds(2));
        assertThat(enviado.getEstado()).isEqualTo(EstadoEnvioFacturacion.ENVIADA);
        assertThat(enviado.getEnviadoAt()).isEqualTo(proximo.plusSeconds(2));
        assertThat(enviado.getProximoIntento()).isNull();
        assertThat(enviado.getErrorCodigo()).isNull();
    }

    @Test
    void reenvioManualPriorizaRechazaEnviandoYReiniciaEstado() {
        repository.crearPendientes(List.of(990020L, 990021L));
        EnvioFacturacion reclamado = repository.reclamar(1, 300, AHORA).get(0);
        Long enviandoId = reclamado.getFacturacionElectronicaId();

        repository.registrarResultado(enviandoId, reclamado.getLeaseToken(),
                EstadoEnvioFacturacion.ERROR_DEFINITIVO, "SIN_EMAIL", "Sin e-mails", null, AHORA);
        EnvioFacturacion reenviado = repository.reenviar(enviandoId, AHORA.plusMinutes(1));
        assertThat(reenviado.getEstado()).isEqualTo(EstadoEnvioFacturacion.PENDIENTE);
        assertThat(reenviado.getIntentos()).isZero();
        assertThat(reenviado.getPrioridad()).isEqualTo(1);
        assertThat(reenviado.getErrorCodigo()).isNull();
        assertThat(reenviado.getEnviadoAt()).isNull();

        List<EnvioFacturacion> lote = repository.reclamar(2, 300, AHORA.plusMinutes(1));
        assertThat(lote).extracting(EnvioFacturacion::getFacturacionElectronicaId)
                .containsExactly(990020L, 990021L);

        assertThatThrownBy(() -> repository.reenviar(enviandoId, AHORA.plusMinutes(2)))
                .isInstanceOf(EnvioFacturacionConflictException.class);
    }

    @Test
    void resumenCuentaEstadosYPrioridades() {
        repository.crearPendientes(List.of(990030L, 990031L, 990032L));
        EnvioFacturacion reclamado = repository.reclamar(1, 300, AHORA).get(0);
        repository.registrarResultado(reclamado.getFacturacionElectronicaId(), reclamado.getLeaseToken(),
                EstadoEnvioFacturacion.ENVIADA, null, null, null, AHORA.plusSeconds(1));
        repository.reenviar(990031L, AHORA);
        EnvioFacturacion error = repository.reclamar(1, 300, AHORA).get(0);
        repository.registrarResultado(error.getFacturacionElectronicaId(), error.getLeaseToken(),
                EstadoEnvioFacturacion.ERROR_TRANSITORIO, "SMTP_ERROR", "timeout", AHORA.plusMinutes(1), AHORA);

        var resumen = repository.resumen();

        assertThat(resumen.getTotal()).isEqualTo(3);
        assertThat(resumen.getEnviadas()).isEqualTo(1);
        assertThat(resumen.getPendientes()).isEqualTo(1);
        assertThat(resumen.getErrorTransitorio()).isEqualTo(1);
        assertThat(resumen.getErrorDefinitivo()).isZero();
        assertThat(resumen.getPrioritarios()).isZero();
        assertThat(resumen.getUltimoEnviadoAt()).isEqualTo(AHORA.plusSeconds(1));
        assertThat(resumen.getUltimosErrores()).hasSize(1);
        assertThat(resumen.getUltimosErrores().get(0).getErrorCodigo()).isEqualTo("SMTP_ERROR");
        assertThat(resumen.getProximoIntento()).isEqualTo(AHORA.plusMinutes(1));
        assertThat(resumen.getPendienteMasAntiguo()).isNotNull();
    }
}
