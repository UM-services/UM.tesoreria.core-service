package um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record AsientoSueldosMovimiento(
        Long cuentaMovimientoId,
        OffsetDateTime fechaContable,
        Integer ordenContable,
        Integer item,
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        Integer comprobanteId,
        String concepto,
        BigDecimal importe) {
}
