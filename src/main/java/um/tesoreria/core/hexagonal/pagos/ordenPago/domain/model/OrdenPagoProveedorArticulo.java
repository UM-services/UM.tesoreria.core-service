package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import java.math.BigDecimal;

public record OrdenPagoProveedorArticulo(Long proveedorArticuloId, Long proveedorMovimientoId, Long articuloId,
                                         BigDecimal precioFinal) {
}
