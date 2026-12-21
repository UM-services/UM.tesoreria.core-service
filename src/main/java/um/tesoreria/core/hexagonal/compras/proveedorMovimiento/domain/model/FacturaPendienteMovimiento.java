package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record FacturaPendienteMovimiento(
        Long proveedorMovimientoId,
        Integer proveedorId,
        Integer comprobanteId,
        OffsetDateTime fechaComprobante,
        OffsetDateTime fechaVencimiento,
        String concepto,
        Integer prefijo,
        Long numeroComprobante,
        BigDecimal importe) {
}
