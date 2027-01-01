package um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record AperturaResponse(
        OffsetDateTime fecha,
        Integer orden,
        String vinculo,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra,
        List<AperturaLineaResponse> lineas) {
}
