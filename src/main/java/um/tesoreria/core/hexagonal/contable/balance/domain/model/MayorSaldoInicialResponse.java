package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import java.math.BigDecimal;

public record MayorSaldoInicialResponse(BigDecimal debe, BigDecimal haber, BigDecimal saldo) {
}
