package um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model;

import java.math.BigDecimal;

public record AsientoAperturaLinea(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe) {
}
