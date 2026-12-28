package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import java.time.OffsetDateTime;

public record SumasSaldosRequest(OffsetDateTime desde, OffsetDateTime hasta) {
}
