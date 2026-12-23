package um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model;

import java.math.BigDecimal;

public record ChequeraSerieArancel(
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        BigDecimal personaId,
        Integer lectivoId,
        Integer geograficaId) {
}
