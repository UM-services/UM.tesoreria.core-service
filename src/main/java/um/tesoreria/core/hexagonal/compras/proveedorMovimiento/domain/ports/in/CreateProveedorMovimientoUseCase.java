package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface CreateProveedorMovimientoUseCase {
    ProveedorMovimiento createProveedorMovimiento(ProveedorMovimiento proveedorMovimiento);

    ProveedorMovimiento createProveedorMovimiento(Request request);

    record Request(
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
}
