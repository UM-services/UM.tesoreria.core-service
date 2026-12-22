package um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record AsientoCierreResultado(
        OffsetDateTime fecha,
        Integer orden,
        String vinculo,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra,
        List<AsientoCierreLinea> lineas) {
}
