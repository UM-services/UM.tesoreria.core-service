package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import java.math.BigDecimal;

public record SaldosCuenta(BigDecimal inicialDebitos, BigDecimal inicialCreditos,
                           BigDecimal debitos, BigDecimal creditos) {

    public static final SaldosCuenta VACIO =
            new SaldosCuenta(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
}
