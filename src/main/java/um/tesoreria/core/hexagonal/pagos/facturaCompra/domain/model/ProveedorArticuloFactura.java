package um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model;

import java.math.BigDecimal;

public record ProveedorArticuloFactura(
        Long proveedorArticuloId,
        Long proveedorMovimientoId,
        Integer orden,
        Long articuloId,
        BigDecimal cantidad,
        String concepto,
        BigDecimal precioUnitario,
        BigDecimal precioFinal,
        BigDecimal entregado,
        BigDecimal asignado,
        String articuloNombre) {
}
