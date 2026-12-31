package um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model;

import java.math.BigDecimal;

public record AsientoInflacionLinea(BigDecimal numeroCuenta,
                                    String nombreCuenta,
                                    Byte debita,
                                    BigDecimal importe) {
}
