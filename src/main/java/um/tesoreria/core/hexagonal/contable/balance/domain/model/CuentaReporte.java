package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import java.math.BigDecimal;

public record CuentaReporte(BigDecimal numeroCuenta, String nombre, Byte integradora) {
}
