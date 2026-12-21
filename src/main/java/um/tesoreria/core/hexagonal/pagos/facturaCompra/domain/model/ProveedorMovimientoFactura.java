package um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ProveedorMovimientoFactura(
        Long proveedorMovimientoId,
        Integer proveedorId,
        String nombreBeneficiario,
        Integer comprobanteId,
        Integer prefijo,
        Long numeroComprobante,
        OffsetDateTime fechaComprobante,
        OffsetDateTime fechaVencimiento,
        BigDecimal neto,
        BigDecimal importe,
        String concepto,
        Integer geograficaId,
        OffsetDateTime fechaContable,
        Integer ordenContable) {
}
