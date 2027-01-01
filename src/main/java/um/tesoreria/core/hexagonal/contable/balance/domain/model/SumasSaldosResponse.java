package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record SumasSaldosResponse(OffsetDateTime desde, OffsetDateTime hasta, List<SumasSaldosFila> cuentas,
                                  Totales totales) {

    public record Totales(BigDecimal inicialDebitos, BigDecimal inicialCreditos, BigDecimal debitos,
                          BigDecimal creditos, BigDecimal saldoDeudor, BigDecimal saldoAcreedor) {
    }
}
