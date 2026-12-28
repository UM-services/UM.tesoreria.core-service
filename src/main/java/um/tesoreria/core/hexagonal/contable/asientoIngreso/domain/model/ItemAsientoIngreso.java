package um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model;

import java.math.BigDecimal;

public record ItemAsientoIngreso(BigDecimal numeroCuenta, Byte debita, BigDecimal importe) {
}
