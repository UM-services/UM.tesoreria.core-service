package um.tesoreria.core.hexagonal.contable.balance.domain.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public final class BalanceFechas {

    private BalanceFechas() {
    }

    public static LocalDate aDia(OffsetDateTime fecha) {
        return fecha == null ? null : fecha.withOffsetSameInstant(ZoneOffset.UTC).toLocalDate();
    }

    public static OffsetDateTime aInicioDeDia(LocalDate dia) {
        return dia == null ? null : dia.atStartOfDay().atOffset(ZoneOffset.UTC);
    }

    public static BigDecimal claveCuenta(BigDecimal numeroCuenta) {
        return numeroCuenta.stripTrailingZeros();
    }

}
