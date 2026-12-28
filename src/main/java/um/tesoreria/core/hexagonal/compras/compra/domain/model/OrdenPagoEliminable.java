package um.tesoreria.core.hexagonal.compras.compra.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Orden de pago anulada candidata a eliminarse (`frmEliminarOrdenPago`). */
public record OrdenPagoEliminable(Long proveedorMovimientoId, Integer prefijo, Long numeroComprobante,
                                  OffsetDateTime fechaComprobante, String nombreBeneficiario, String concepto,
                                  BigDecimal importe, OffsetDateTime fechaAnulacion, String motivo,
                                  Integer geograficaId, boolean ejercicioBloqueado) {
}
