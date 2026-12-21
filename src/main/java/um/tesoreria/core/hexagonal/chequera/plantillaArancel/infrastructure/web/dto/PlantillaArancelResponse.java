package um.tesoreria.core.hexagonal.chequera.plantillaArancel.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PlantillaArancelResponse(
        Integer facultadId, Integer lectivoId, Integer tipochequeraId, Integer aranceltipoId,
        Integer productoId, Integer alternativaId, Integer cuotaId, Integer mes, Integer anho,
        BigDecimal porcentaje,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime vencimiento1, BigDecimal importe1, BigDecimal importe1original,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime vencimiento2, BigDecimal importe2, BigDecimal importe2original,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime vencimiento3, BigDecimal importe3, BigDecimal importe3original) {
}
