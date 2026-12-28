package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record OrdenPagoPago(Long proveedorPagoId, Long proveedorMovimientoIdPago,
                           Long proveedorMovimientoIdFactura, BigDecimal importeAplicado,
                           OffsetDateTime fechaPago, Byte trazaContable) {
}
