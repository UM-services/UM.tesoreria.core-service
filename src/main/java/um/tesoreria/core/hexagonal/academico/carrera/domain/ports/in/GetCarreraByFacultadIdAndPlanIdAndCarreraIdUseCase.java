package um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import java.util.Optional;

public interface GetCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase {
    Optional<Carrera> getCarreraByFacultadIdAndPlanIdAndCarreraId(Integer facultadId, Integer planId, Integer carreraId);
}
