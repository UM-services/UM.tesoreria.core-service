package um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model;

import java.math.BigDecimal;

public record ProveedorFactura(Integer proveedorId, String razonSocial, BigDecimal numeroCuenta) {
}
