package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import java.math.BigDecimal;

public record OrdenPagoEntregaDetalle(Long entregaDetalleId, Long entregaId, Long articuloId,
                                      Long proveedorMovimientoId, BigDecimal cantidad) {
}
