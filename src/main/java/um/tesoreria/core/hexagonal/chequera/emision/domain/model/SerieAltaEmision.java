package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import java.math.BigDecimal;

/** Fila del patrón de altas de chequeras usada por la generación masiva. */
public record SerieAltaEmision(
        Long chequeraId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        BigDecimal personaId,
        Integer documentoId,
        Integer lectivoId,
        Integer arancelTipoId,
        Integer cursoId,
        Integer alternativaId,
        Byte enviado,
        String personaApellido,
        String personaNombre) {
}
