package um.tesoreria.core.hexagonal.contable.balance.domain.model;

import java.time.OffsetDateTime;
import java.util.List;

public record MayorConsultaResponse(OffsetDateTime desde, OffsetDateTime hasta, List<MayorCuentaResponse> cuentas) {
}
