package um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.web.dto;

import java.math.BigDecimal;

public record PersonaSuspendidoRequest(
        Long personaSuspendidoId,
        BigDecimal personaId,
        Integer documentoId,
        Integer facultadId,
        Integer geograficaId,
        Byte notificado) {
}
