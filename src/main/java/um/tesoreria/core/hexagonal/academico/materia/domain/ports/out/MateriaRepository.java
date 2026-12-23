package um.tesoreria.core.hexagonal.academico.materia.domain.ports.out;

import um.tesoreria.core.hexagonal.academico.materia.domain.model.Materia;

import java.util.List;
import java.util.Optional;

public interface MateriaRepository {

    List<Materia> findAll();

    List<Materia> findAllByFacultadId(Integer facultadId);

    Optional<Materia> findByFacultadIdAndPlanIdAndMateriaId(Integer facultadId, Integer planId, String materiaId);
}
