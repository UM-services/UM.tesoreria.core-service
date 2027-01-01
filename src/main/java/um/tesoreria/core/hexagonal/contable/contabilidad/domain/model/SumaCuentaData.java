package um.tesoreria.core.hexagonal.contable.contabilidad.domain.model;

import java.math.BigDecimal;

public record SumaCuentaData(BigDecimal numeroCuenta, BigDecimal debitos, BigDecimal creditos) {
}
