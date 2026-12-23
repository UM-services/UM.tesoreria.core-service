package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Fila del listado de órdenes de pago. */
public record OrdenPagoResumen(Long proveedorMovimientoId,
                               Integer prefijo,
                               Long numeroComprobante,
                               Integer proveedorId,
                               String proveedor,
                               String nombreBeneficiario,
                               String concepto,
                               OffsetDateTime fechaComprobante,
                               BigDecimal importe,
                               OffsetDateTime fechaAnulacion,
                               Integer geograficaId) {

    public boolean anulada() {
        return fechaAnulacion != null;
    }
}
