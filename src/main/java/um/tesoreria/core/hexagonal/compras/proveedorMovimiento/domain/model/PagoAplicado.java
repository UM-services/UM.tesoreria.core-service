package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * Pago aplicado a un comprobante, en el modelo propio del slice de movimientos de proveedor.
 * Los importes de la orden de pago se agregan sólo cuando el detalle los necesita; los ids
 * permiten resolverlos por los puertos públicos de pagos.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagoAplicado {

    private Long proveedorPagoId;
    private Long proveedorMovimientoIdPago;
    private Long proveedorMovimientoIdFactura;
    private BigDecimal importeAplicado;
    private OffsetDateTime fechaPago;
    private Byte trazaContable;
    private LocalDateTime created;
    private LocalDateTime updated;
    private OrdenPagoResumen ordenPago;

    public record OrdenPagoResumen(Long proveedorMovimientoId,
                                   Integer proveedorId,
                                   String nombreBeneficiario,
                                   Integer comprobanteId,
                                   String comprobanteDescripcion,
                                   OffsetDateTime fechaComprobante,
                                   Integer prefijo,
                                   Long numeroComprobante,
                                   BigDecimal importe,
                                   BigDecimal cancelado,
                                   OffsetDateTime fechaAnulacion) {
    }
}
