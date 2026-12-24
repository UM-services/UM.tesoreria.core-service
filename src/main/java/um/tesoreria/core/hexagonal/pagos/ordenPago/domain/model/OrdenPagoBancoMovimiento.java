package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record OrdenPagoBancoMovimiento(Long bancariaId, OffsetDateTime fecha, Long orden, String tipo,
                                      String numeroComprobante, String concepto, BigDecimal importe,
                                      BigDecimal numeroCuenta, Byte debita, OffsetDateTime fechaConciliacion,
                                      Byte anulado, OffsetDateTime fechaContable, Integer ordenContable,
                                      Long valorMovimientoId) {
}
