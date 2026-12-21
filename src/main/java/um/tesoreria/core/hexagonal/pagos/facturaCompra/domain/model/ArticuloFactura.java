package um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model;

import java.math.BigDecimal;

public record ArticuloFactura(Long articuloId, String nombre, BigDecimal numeroCuenta, Byte directo) {
}
