package um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CuentaMovimientoFactura(
        Long cuentaMovimientoId,
        OffsetDateTime fechaContable,
        Integer ordenContable,
        Integer item,
        BigDecimal numeroCuenta,
        Byte debita,
        Integer comprobanteId,
        String concepto,
        BigDecimal importe,
        Long proveedorMovimientoId,
        String cuentaNombre) {
}
