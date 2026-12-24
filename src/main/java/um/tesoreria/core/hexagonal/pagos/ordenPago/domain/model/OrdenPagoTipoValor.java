package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import java.math.BigDecimal;

public record OrdenPagoTipoValor(Integer valorId, String concepto, String categoria, BigDecimal numeroCuenta) {
}
