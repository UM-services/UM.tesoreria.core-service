package um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model;

import java.time.OffsetDateTime;

public record ProveedorPagoDesincronizado(Long proveedorPagoId, OffsetDateTime fechaEmision) {
}
