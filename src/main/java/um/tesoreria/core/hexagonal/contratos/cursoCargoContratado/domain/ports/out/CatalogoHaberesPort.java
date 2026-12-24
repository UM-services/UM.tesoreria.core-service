package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.out;

import java.util.List;

import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CargoTipo;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoHaberes;

/**
 * Catálogos de cursos y tipos de cargo que necesita la asignación de contratados a cursos.
 *
 * <p>Es el único punto de Contratados que depende de Haberes. El frontend nunca consume
 * estos datos directo del otro servicio: los lee a través de este puerto y de los endpoints
 * de catálogo de Tesorería.
 */
public interface CatalogoHaberesPort {

    List<CargoTipo> cargos();

    CargoTipo findByCargoTipoId(Integer cargoTipoId);

    CursoHaberes findByCursoId(Long cursoId);

    List<CursoHaberes> cursos(Integer facultadId, Integer geograficaId);

    List<CursoHaberes> buscarCursos(Integer facultadId, Integer geograficaId, List<String> condiciones);

}
