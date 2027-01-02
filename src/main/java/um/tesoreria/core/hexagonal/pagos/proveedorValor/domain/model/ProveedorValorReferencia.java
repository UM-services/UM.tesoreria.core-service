package um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model;

/** Vínculo entre una orden de pago y uno de sus valores, sin el resto de las columnas. */
public record ProveedorValorReferencia(Long proveedorMovimientoId, Long valorMovimientoId) {
}
