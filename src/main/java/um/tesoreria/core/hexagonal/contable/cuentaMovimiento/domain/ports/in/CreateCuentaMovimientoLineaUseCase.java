package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface CreateCuentaMovimientoLineaUseCase {

    Long createLinea(Linea linea);

    record Linea(
            OffsetDateTime fechaContable,
            Integer ordenContable,
            Integer item,
            BigDecimal numeroCuenta,
            Byte debita,
            Integer comprobanteId,
            String concepto,
            BigDecimal importe,
            Integer proveedorId,
            Long proveedorMovimientoId,
            Long trackId) {
    }
}
