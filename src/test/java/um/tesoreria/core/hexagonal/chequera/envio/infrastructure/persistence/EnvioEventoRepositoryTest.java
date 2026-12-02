package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioEventoTipo;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitudEstado;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioEventoEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioEventoRepository;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el mapeo de la bitácora append-only y la lectura por chequera que usa la auditoría.
 */
@SpringBootTest
@Transactional
class EnvioEventoRepositoryTest {

    @Autowired
    private JpaEnvioEventoRepository repository;

    @Test
    void persisteLosIntentosYLosDevuelvePorChequera() {
        repository.saveAndFlush(evento(900101L, EnvioEventoTipo.SOLICITUD, EnvioSolicitudEstado.PENDIENTE));
        repository.saveAndFlush(evento(900101L, EnvioEventoTipo.ENVIADO, EnvioSolicitudEstado.ENVIADO));
        repository.saveAndFlush(evento(900102L, EnvioEventoTipo.SOLICITUD, EnvioSolicitudEstado.PENDIENTE));

        List<EnvioEventoEntity> eventos = repository.findAllByChequeraIdInOrderByCreatedAsc(
                List.of(900101L));

        assertThat(eventos).hasSize(2);
        assertThat(eventos).extracting(EnvioEventoEntity::getTipo)
                .containsExactlyInAnyOrder(EnvioEventoTipo.SOLICITUD, EnvioEventoTipo.ENVIADO);
        assertThat(eventos).allSatisfy(evento -> {
            assertThat(evento.getCreated()).isNotNull();
            assertThat(evento.getSolicitudId()).isNotNull();
            assertThat(evento.getOrigen()).isEqualTo("MANUAL");
        });
    }

    @Test
    void conservaElOperadorYElMensajeDelReenvio() {
        var evento = evento(900103L, EnvioEventoTipo.REENVIO, EnvioSolicitudEstado.PENDIENTE);
        evento.setOperador("vtorre");
        evento.setMensaje("Reenvío pedido desde la auditoría");

        repository.saveAndFlush(evento);

        assertThat(repository.findAllByChequeraIdInOrderByCreatedAsc(List.of(900103L)))
                .singleElement()
                .satisfies(guardado -> {
                    assertThat(guardado.getOperador()).isEqualTo("vtorre");
                    assertThat(guardado.getMensaje()).isEqualTo("Reenvío pedido desde la auditoría");
                    assertThat(guardado.getIntento()).isZero();
                });
    }

    private static EnvioEventoEntity evento(Long chequeraId, EnvioEventoTipo tipo,
                                            EnvioSolicitudEstado estado) {
        return EnvioEventoEntity.builder()
                .eventoId(UUID.randomUUID())
                .solicitudId(UUID.randomUUID())
                .chequeraId(chequeraId)
                .facultadId(15)
                .tipoChequeraId(400)
                .chequeraSerieId(1567L)
                .lectivoId(37)
                .origen("MANUAL")
                .tipo(tipo)
                .estado(estado)
                .intento(0)
                .build();
    }

}
