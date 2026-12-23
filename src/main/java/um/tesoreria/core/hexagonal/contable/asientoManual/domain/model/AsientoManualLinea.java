package um.tesoreria.core.hexagonal.contable.asientoManual.domain.model;

import java.math.BigDecimal;

public record AsientoManualLinea(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe) {
}
