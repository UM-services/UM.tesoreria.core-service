package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.out;

import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratado;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CursoCargoContratadoRepository {

    List<CursoCargoContratado> findAllByContrato(Long contratoId, Integer anho, Integer mes, BigDecimal personaId,
                                                 Integer documentoId);

    List<CursoCargoContratado> findAllByCursoIdAndContratoId(Long cursoId, Long contratoId);

    List<CursoCargoContratado> findAllByAnhoAndMes(Integer anho, Integer mes);

    Optional<CursoCargoContratado> findByCursoCargoContratadoId(Long cursoCargoContratadoId);

    List<CursoCargoContratado> saveAll(List<CursoCargoContratado> cargos);

    void deleteAllByCursoIdAndContratoId(Long cursoId, Long contratoId);

    void deleteAllByContratoIdAndAnhoAndMes(Long contratoId, Integer anho, Integer mes);
}
