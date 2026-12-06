package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.dto;

import java.util.List;

public record RecalcularBarrasLoteResponse(
        int procesadas,
        int recalculadas,
        List<OmitidaResponse> omitidas) {

    public record OmitidaResponse(Long chequeraCuotaId, String motivo) {
    }
}
