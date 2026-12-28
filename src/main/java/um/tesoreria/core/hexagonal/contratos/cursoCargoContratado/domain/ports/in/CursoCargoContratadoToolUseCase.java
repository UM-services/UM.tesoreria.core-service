package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.in;

import java.math.BigDecimal;
import java.util.List;

public interface CursoCargoContratadoToolUseCase {

    record CursoCargoData(Long cursoCargoContratadoId, Long cursoId, Integer anho, Integer mes, Long contratoId,
                          BigDecimal personaId, Integer documentoId, Integer cargoTipoId,
                          BigDecimal horasSemanales, BigDecimal horasTotales, Integer designacionTipoId,
                          Integer categoriaId, Long cursoCargoNovedadId, Byte acreditado) {
    }

    List<CursoCargoData> findAllByCursoIdAndContratoId(Long cursoId, Long contratoId);

    List<CursoCargoData> findAllByAnhoAndMes(Integer anho, Integer mes);

    CursoCargoData findByCursoCargo(Long cursoCargoContratadoId);

    List<CursoCargoData> saveAll(List<CursoCargoData> cargos);

    void deleteAllByCursoIdAndContratoId(Long cursoId, Long contratoId);

    void deleteAllByContratoIdAndAnhoAndMes(Long contratoId, Integer anho, Integer mes);
}
