package um.tesoreria.core.hexagonal.academico.materia.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.materia.domain.model.Materia;

import java.util.List;

public interface GetMateriasByFacultadIdUseCase {

    List<Materia> getByFacultadId(Integer facultadId);
}
