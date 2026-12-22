package um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model;

import java.math.BigDecimal;

public record CuentaIngreso(BigDecimal numeroCuenta, String nombre) {
}
