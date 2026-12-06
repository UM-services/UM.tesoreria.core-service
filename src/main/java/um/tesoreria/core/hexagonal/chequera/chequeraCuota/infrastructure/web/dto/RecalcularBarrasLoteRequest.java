package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.dto;

import java.util.List;

public record RecalcularBarrasLoteRequest(List<Long> chequeraCuotaIds) {
}
