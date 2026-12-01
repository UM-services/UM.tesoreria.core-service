package um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** Resultado de registrar o consultar el asiento de sueldos de un período. */
public record AsientoSueldosResultado(
        OffsetDateTime fecha,
        Integer orden,
        String vinculo,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        boolean cuadra,
        List<AsientoSueldosLinea> lineas) {
}
