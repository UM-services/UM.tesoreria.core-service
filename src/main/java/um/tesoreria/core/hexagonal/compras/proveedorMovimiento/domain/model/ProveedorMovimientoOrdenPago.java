package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Cabecera mínima de una orden de pago para listado y edición de sus datos descriptivos. */
public record ProveedorMovimientoOrdenPago(
        Long proveedorMovimientoId,
        Integer prefijo,
        Long numeroComprobante,
        Integer proveedorId,
        String nombreBeneficiario,
        String concepto,
        OffsetDateTime fechaComprobante,
        BigDecimal importe,
        OffsetDateTime fechaAnulacion,
        Integer geograficaId) {
}
