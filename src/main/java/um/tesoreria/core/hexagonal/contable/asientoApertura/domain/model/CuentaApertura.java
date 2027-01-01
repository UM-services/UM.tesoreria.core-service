package um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model;

import java.math.BigDecimal;

public record CuentaApertura(BigDecimal numeroCuenta, String nombre) {
}
