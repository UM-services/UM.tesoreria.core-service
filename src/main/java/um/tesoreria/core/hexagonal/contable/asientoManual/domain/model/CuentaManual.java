package um.tesoreria.core.hexagonal.contable.asientoManual.domain.model;

import java.math.BigDecimal;

public record CuentaManual(BigDecimal numeroCuenta, String nombre) {
}
