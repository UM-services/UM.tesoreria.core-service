package um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model;

import java.math.BigDecimal;

public record CuentaCierre(BigDecimal numeroCuenta, String nombre) {
}
