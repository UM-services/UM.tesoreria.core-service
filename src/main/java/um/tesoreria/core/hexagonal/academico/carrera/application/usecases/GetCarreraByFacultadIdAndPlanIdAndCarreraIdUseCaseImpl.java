package um.tesoreria.core.hexagonal.academico.carrera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out.CarreraRepository;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetCarreraByFacultadIdAndPlanIdAndCarreraIdUseCaseImpl implements GetCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase {
    private final CarreraRepository repository;

    @Override
    public Optional<Carrera> getCarreraByFacultadIdAndPlanIdAndCarreraId(Integer facultadId, Integer planId, Integer carreraId) {
        return repository.findByFacultadIdAndPlanIdAndCarreraId(facultadId, planId, carreraId);
    }
}
