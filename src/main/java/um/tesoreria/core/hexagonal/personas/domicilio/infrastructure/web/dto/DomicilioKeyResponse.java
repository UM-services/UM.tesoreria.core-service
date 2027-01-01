package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

public record DomicilioKeyResponse(
        String unified, Long domicilioId, BigDecimal personaId, Integer documentoId,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime fecha,
        String calle, String puerta, String piso, String dpto, String telefono, String movil,
        String observaciones, String codigoPostal, Integer facultadId, Integer provinciaId,
        Integer localidadId, String emailPersonal, String emailInstitucional, String laboral,
        LocalDateTime created, LocalDateTime updated) {
}
