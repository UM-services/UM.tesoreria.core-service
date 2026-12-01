package um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record AsientoSueldosResponse(
        OffsetDateTime fecha,
        Integer orden,
        String vinculo,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra,
        List<AsientoSueldosLineaResponse> lineas) {
}
