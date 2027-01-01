package um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record AsientoInflacionResultado(OffsetDateTime fecha,
                                        Integer orden,
                                        String vinculo,
                                        BigDecimal totalDebe,
                                        BigDecimal totalHaber,
                                        boolean cuadra,
                                        List<AsientoInflacionLinea> lineas) {
}
