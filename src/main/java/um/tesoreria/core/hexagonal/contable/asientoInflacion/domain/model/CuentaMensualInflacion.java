package um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model;

import java.math.BigDecimal;

public record CuentaMensualInflacion(BigDecimal cuenta, String nombre, BigDecimal debe, BigDecimal haber) {
}
