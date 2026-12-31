package um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record AsientoInflacionResponse(OffsetDateTime fecha,
                                       Integer orden,
                                       String vinculo,
                                       BigDecimal totalDebe,
                                       BigDecimal totalHaber,
                                       boolean cuadra,
                                       List<AsientoInflacionLineaResponse> lineas) {
}
