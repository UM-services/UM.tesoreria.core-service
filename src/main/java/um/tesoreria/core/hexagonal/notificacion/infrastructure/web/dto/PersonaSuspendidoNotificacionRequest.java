package um.tesoreria.core.hexagonal.notificacion.infrastructure.web.dto;

import java.math.BigDecimal;

public record PersonaSuspendidoNotificacionRequest(
        Long personaSuspendidoId,
        BigDecimal personaId,
        Integer documentoId,
        Integer facultadId,
        Integer geograficaId,
        Byte notificado) {
}
