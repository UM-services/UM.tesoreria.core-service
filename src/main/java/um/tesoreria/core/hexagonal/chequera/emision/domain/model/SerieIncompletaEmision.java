package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import java.math.BigDecimal;

/** Fila de la vista de chequeras incompletas usada por la reparación masiva. */
public record SerieIncompletaEmision(
        Long chequeraId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        BigDecimal personaId,
        Integer documentoId,
        Integer enviado,
        String personaApellido,
        String personaNombre) {
}
