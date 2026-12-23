package um.tesoreria.core.hexagonal.notificacion.domain.model;

import java.time.OffsetDateTime;

public record ProveedorMovimientoNotificacion(
        Long proveedorMovimientoId,
        Integer proveedorId,
        Integer comprobanteId,
        Integer prefijo,
        Long numeroComprobante,
        OffsetDateTime fechaComprobante) {
}
