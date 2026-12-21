package um.tesoreria.core.hexagonal.contable.balance.domain.model;

public record ProveedorMovimientoReporte(Integer prefijo, Long numeroComprobante, String nombreBeneficiario,
                                         String comprobanteDescripcion) {
}
