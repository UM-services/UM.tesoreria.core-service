package um.tesoreria.core.hexagonal.personas.postal.infrastructure.web.dto;

import java.time.LocalDateTime;

public record PostalResponse(
        Integer codigopostal,
        String distrito,
        String localidad,
        String provincia,
        LocalDateTime created,
        LocalDateTime updated) {
}
