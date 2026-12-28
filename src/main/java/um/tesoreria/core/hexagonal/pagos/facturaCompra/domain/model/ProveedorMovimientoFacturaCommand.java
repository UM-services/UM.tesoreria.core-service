package um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ProveedorMovimientoFacturaCommand(
        Integer proveedorId,
        String nombreBeneficiario,
        Integer comprobanteId,
        OffsetDateTime fechaComprobante,
        OffsetDateTime fechaVencimiento,
        Integer prefijo,
        Long numeroComprobante,
        BigDecimal netoSinDescuento,
        BigDecimal descuento,
        BigDecimal neto,
        BigDecimal importe,
        BigDecimal cancelado,
        OffsetDateTime fechaContable,
        Integer ordenContable,
        String concepto,
        Byte conCargo,
        Byte solicitaFactura,
        Integer geograficaId) {
}
