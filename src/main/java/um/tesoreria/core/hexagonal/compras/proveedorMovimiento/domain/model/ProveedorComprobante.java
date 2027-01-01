package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Aplicación de una orden de pago sobre otro comprobante
 * (tabla {@code movprov_detallecomprobantes}). Sólo IDs de movimientos.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorComprobante {
    private Long proveedorComprobanteId;
    private Long proveedorMovimientoIdOrdenPago;
    private Long proveedorMovimientoIdComprobante;
    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;
    @Builder.Default
    private Byte trazaContable = 0;
}
