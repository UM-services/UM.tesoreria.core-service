package um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import java.util.List;

public interface GetCarreraByFacultadIdUseCase {
    List<Carrera> getCarreraByFacultadId(Integer facultadId);
}
