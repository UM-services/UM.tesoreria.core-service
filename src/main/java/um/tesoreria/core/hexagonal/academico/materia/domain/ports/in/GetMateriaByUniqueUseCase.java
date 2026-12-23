package um.tesoreria.core.hexagonal.academico.materia.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.materia.domain.model.Materia;

import java.util.Optional;

public interface GetMateriaByUniqueUseCase {

    Optional<Materia> getByUnique(Integer facultadId, Integer planId, String materiaId);
}
