package um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model;

import java.math.BigDecimal;

public record ChequeraSerieFileData(BigDecimal personaId, Integer documentoId) {
}
