package um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model;

public record ComprobanteFactura(Integer comprobanteId, String descripcion, Byte debita) {
}
