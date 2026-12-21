package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record BajaProcesoRequest(
        Long bajaId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Long chequeraId,
        Integer lectivoId,
        BigDecimal personaId,
        Integer documentoId,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime fecha,
        String observaciones,
        Byte egresado) {
}
