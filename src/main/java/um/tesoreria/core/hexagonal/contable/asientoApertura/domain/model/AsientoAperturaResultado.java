package um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record AsientoAperturaResultado(
        OffsetDateTime fecha,
        Integer orden,
        String vinculo,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra,
        List<AsientoAperturaLinea> lineas) {
}
