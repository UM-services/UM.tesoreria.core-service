package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

public record OrdenPagoProveedorValor(Long proveedorValorId, Long proveedorMovimientoId, Integer orden,
                                     Long valorMovimientoId) {
}
