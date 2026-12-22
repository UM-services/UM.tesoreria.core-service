package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model;

import java.time.OffsetDateTime;

public record EntregaAsiento(OffsetDateTime fechaContable, Integer ordenContable) {
}
