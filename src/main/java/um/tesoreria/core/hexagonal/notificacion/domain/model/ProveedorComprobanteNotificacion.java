package um.tesoreria.core.hexagonal.notificacion.domain.model;

import java.math.BigDecimal;

public record ProveedorComprobanteNotificacion(Long proveedorMovimientoIdComprobante, BigDecimal importe) {
}
