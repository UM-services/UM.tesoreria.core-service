package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model;

import java.math.BigDecimal;

public record ChequeraSerieMaterias(
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer lectivoId,
        Integer geograficaId,
        BigDecimal personaId,
        Integer documentoId) {
}
