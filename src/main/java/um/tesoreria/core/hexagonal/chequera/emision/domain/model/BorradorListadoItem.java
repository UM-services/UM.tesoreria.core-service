package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Fila liviana del listado de borradores abiertos. */
public record BorradorListadoItem(
        Long borradorId,
        String estado,
        BigDecimal personaId,
        Integer documentoId,
        String personaApellido,
        String personaNombre,
        Integer facultadId,
        String facultadNombre,
        Integer geograficaId,
        String geograficaNombre,
        Integer tipoChequeraId,
        String tipoChequeraNombre,
        Integer lectivoId,
        String lectivoNombre,
        Integer alternativaId,
        Integer arancelTipoId,
        Long chequeraSerieId,
        BigDecimal totalBorrador,
        String usuarioId,
        String usuarioNombre,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
