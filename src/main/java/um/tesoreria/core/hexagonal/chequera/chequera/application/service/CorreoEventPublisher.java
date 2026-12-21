package um.tesoreria.core.hexagonal.chequera.chequera.application.service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import um.tesoreria.core.event.CorreoEvent;
import um.tesoreria.core.event.CorreoPayload;
import um.tesoreria.core.event.ReferenciaNotificacion;
import um.tesoreria.core.event.Remitente;
import um.tesoreria.core.event.SendChequeraEvent;
import um.tesoreria.core.event.SendCuotaEvent;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.PublicarCorreoUseCase;

/**
 * Publica en Kafka las solicitudes de correo. Core no habla SMTP: el único servicio que envía es
 * {@code tesoreria-sender}.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CorreoEventPublisher implements PublicarCorreoUseCase {

    public static final String TOPIC_CORREO = "send-correo";
    public static final String TOPIC_CHEQUERA = "send-chequera";
    public static final String TOPIC_CUOTA = "send-cuota";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public String publicar(String remitente, List<String> para, String replyTo, String asunto, String cuerpo,
                           String referenciaTipo, String referenciaId) {
        CorreoPayload payload = CorreoPayload.builder()
                .remitente(Remitente.valueOf(remitente))
                .para(para == null ? new ArrayList<>() : new ArrayList<>(para))
                .replyTo(replyTo)
                .asunto(asunto)
                .cuerpo(cuerpo)
                .referencia(referenciaTipo == null ? null : ReferenciaNotificacion.builder()
                        .tipo(referenciaTipo)
                        .id(referenciaId)
                        .build())
                .build();
        return publicar(payload);
    }

    public String publicar(CorreoPayload payload) {
        var event = CorreoEvent.builder()
                .eventType(CorreoEvent.TIPO)
                .version(CorreoEvent.VERSION_ACTUAL)
                .eventId(UUID.randomUUID().toString())
                .occurredAt(OffsetDateTime.now())
                .payload(payload)
                .build();
        kafkaTemplate.send(TOPIC_CORREO, event.getEventId(), event);
        log.debug("CorreoEvent publicado en {}: {}", TOPIC_CORREO, event.getEventId());
        return event.getEventId();
    }

    public void publicarChequera(SendChequeraEvent event) {
        kafkaTemplate.send(TOPIC_CHEQUERA, event);
        log.debug("SendChequeraEvent publicado en {}: {}", TOPIC_CHEQUERA, event);
    }

    public void publicarCuota(Long chequeraCuotaId) {
        var event = SendCuotaEvent.builder().chequeraCuotaId(chequeraCuotaId).build();
        kafkaTemplate.send(TOPIC_CUOTA, event);
        log.debug("SendCuotaEvent publicado en {}: {}", TOPIC_CUOTA, event);
    }

}
