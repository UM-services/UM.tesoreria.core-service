package um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PersonaSuspendidoResponse(
        Long personaSuspendidoId,
        BigDecimal personaId,
        Integer documentoId,
        Integer facultadId,
        Integer geograficaId,
        Byte notificado,
        LocalDateTime created,
        LocalDateTime updated) {
}
