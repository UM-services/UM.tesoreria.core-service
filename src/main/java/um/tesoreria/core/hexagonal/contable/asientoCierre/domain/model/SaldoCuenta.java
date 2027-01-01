package um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model;

import java.math.BigDecimal;

public record SaldoCuenta(BigDecimal numeroCuenta, BigDecimal debitos, BigDecimal creditos) {
}
