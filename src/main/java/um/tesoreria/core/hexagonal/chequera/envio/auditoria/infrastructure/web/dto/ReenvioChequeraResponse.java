package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Estado de la solicitud después de disparar el reenvío. */
public record ReenvioChequeraResponse(
        UUID solicitudId,
        Long chequeraId,
        String estado,
        Integer intentos,
        OffsetDateTime enviadoAt) {
}
