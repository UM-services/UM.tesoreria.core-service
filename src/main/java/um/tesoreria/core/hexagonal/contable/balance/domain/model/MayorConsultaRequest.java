package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record MayorConsultaRequest(OffsetDateTime desde, OffsetDateTime hasta, java.util.List<BigDecimal> cuentas,
                                   BigDecimal cuentaDesde, BigDecimal cuentaHasta) {
}
