package um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.carrera.domain.model.CarreraKey;

import java.util.List;

public interface GetCarreraKeysByFacultadIdUseCase {

    List<CarreraKey> getByFacultadId(Integer facultadId);
}
