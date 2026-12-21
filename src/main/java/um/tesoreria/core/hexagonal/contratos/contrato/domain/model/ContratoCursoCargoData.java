package um.tesoreria.core.hexagonal.contratos.contrato.domain.model;

import java.math.BigDecimal;

public record ContratoCursoCargoData(Long cursoCargoContratadoId, Long cursoId, Integer anho, Integer mes,
                                     Long contratoId, BigDecimal personaId, Integer documentoId,
                                     Integer cargoTipoId, BigDecimal horasSemanales, BigDecimal horasTotales,
                                     Integer designacionTipoId, Integer categoriaId,
                                     Long cursoCargoNovedadId, Byte acreditado) {
}
