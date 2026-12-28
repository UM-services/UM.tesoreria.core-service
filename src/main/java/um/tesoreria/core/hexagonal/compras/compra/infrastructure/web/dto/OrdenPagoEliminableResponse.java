package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record OrdenPagoEliminableResponse(Long proveedorMovimientoId, Integer prefijo, Long numeroComprobante,
                                          OffsetDateTime fechaComprobante, String nombreBeneficiario,
                                          String concepto, BigDecimal importe, OffsetDateTime fechaAnulacion,
                                          String motivo, Integer geograficaId, boolean ejercicioBloqueado) {
}
