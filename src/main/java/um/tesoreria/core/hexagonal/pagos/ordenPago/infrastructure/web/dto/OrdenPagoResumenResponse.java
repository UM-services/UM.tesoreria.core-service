package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record OrdenPagoResumenResponse(Long proveedorMovimientoId,
                                       Integer prefijo,
                                       Long numeroComprobante,
                                       Integer proveedorId,
                                       String proveedor,
                                       String nombreBeneficiario,
                                       String concepto,
                                       OffsetDateTime fechaComprobante,
                                       BigDecimal importe,
                                       OffsetDateTime fechaAnulacion,
                                       Boolean anulada,
                                       Integer geograficaId) {
}
