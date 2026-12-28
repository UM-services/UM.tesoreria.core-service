package um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.model;

import java.math.BigDecimal;

public record CuentaResumen(BigDecimal numeroCuenta, String nombre) {
}
