package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface CreateCuentaMovimientoUseCase {
    CuentaMovimiento createCuentaMovimiento(CuentaMovimiento cuentaMovimiento);

    CuentaMovimiento createCuentaMovimientoCompleto(OffsetDateTime fechaContable, Integer ordenContable, Integer item,
                                                    BigDecimal numeroCuenta, Byte debita, Integer comprobanteId,
                                                    String concepto, BigDecimal importe, Integer proveedorId,
                                                    Integer numeroAnulado, Integer version,
                                                    Long proveedorMovimientoId,
                                                    Long proveedorMovimientoIdOrdenPago, Byte apertura,
                                                    Long trackId);
}
