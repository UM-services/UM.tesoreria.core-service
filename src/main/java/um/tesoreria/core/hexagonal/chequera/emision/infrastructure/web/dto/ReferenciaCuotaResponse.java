package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.dto;

import java.math.BigDecimal;

public record ReferenciaCuotaResponse(
        Long chequeraCuotaId,
        String key,
        String regla,
        String origen,
        BigDecimal valor) {
}
