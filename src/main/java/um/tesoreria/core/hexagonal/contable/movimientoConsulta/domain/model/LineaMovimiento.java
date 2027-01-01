package um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Línea de {@code movcon} leída por este slice: columnas escalares, sin asociaciones. */
public record LineaMovimiento(
        Long cuentaMovimientoId,
        OffsetDateTime fechaContable,
        Integer ordenContable,
        Integer item,
        BigDecimal numeroCuenta,
        Byte debita,
        BigDecimal importe,
        String concepto,
        Integer comprobanteId,
        Integer proveedorId,
        Byte apertura) {
}
