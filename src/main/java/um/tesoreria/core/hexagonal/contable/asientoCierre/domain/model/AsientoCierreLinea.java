package um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model;

import java.math.BigDecimal;

public record AsientoCierreLinea(
        BigDecimal numeroCuenta,
        String nombreCuenta,
        Byte debita,
        BigDecimal importe) {
}
