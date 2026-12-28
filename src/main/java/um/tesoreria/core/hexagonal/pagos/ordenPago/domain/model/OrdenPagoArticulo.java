package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import java.math.BigDecimal;

public record OrdenPagoArticulo(Long articuloId, String nombre, BigDecimal numeroCuenta) {
}
