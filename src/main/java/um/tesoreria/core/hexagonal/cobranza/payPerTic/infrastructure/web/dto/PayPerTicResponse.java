package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

public record PayPerTicResponse(
        String payperticId,
        String externaltransactionId,
        String conceptId,
        String conceptdescription,
        String payername,
        String payeremail,
        String payernumberId,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime uploaddate,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime duedate,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime paymentdate,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime accreditationdate,
        BigDecimal amount,
        BigDecimal arancelrecaudacion,
        BigDecimal ivaservicio,
        BigDecimal costomediopago,
        BigDecimal costofinanciacion,
        BigDecimal otroscostos,
        BigDecimal impuestosrefacturacion,
        BigDecimal totalfactura,
        String sheet,
        Byte importado,
        LocalDateTime created,
        LocalDateTime updated) {
}
