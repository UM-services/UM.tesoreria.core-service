package um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

public record ProveedorPago(
        Long proveedorPagoId,
        Long proveedorMovimientoIdPago,
        Long proveedorMovimientoIdFactura,
        BigDecimal importeAplicado,
        OffsetDateTime fechaPago,
        Byte trazaContable,
        LocalDateTime created,
        LocalDateTime updated
) {

    public ProveedorPago(Long proveedorPagoId, Long proveedorMovimientoIdPago,
                         Long proveedorMovimientoIdFactura, BigDecimal importeAplicado,
                         OffsetDateTime fechaPago, Byte trazaContable) {
        this(proveedorPagoId, proveedorMovimientoIdPago, proveedorMovimientoIdFactura,
                importeAplicado, fechaPago, trazaContable, null, null);
    }
}
