package um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out;

import um.tesoreria.core.hexagonal.academico.carrera.domain.model.CarreraKey;

import java.util.List;

public interface CarreraKeyRepository {

    List<CarreraKey> findAllByFacultadId(Integer facultadId);
}
