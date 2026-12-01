package um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model;

import java.math.BigDecimal;

/** Línea de un asiento de sueldos generado por haberes. */
public record AsientoSueldosLinea(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe,
        String concepto) {
}
