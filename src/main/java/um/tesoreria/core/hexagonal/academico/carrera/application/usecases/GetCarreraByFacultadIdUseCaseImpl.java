package um.tesoreria.core.hexagonal.academico.carrera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraByFacultadIdUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out.CarreraRepository;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetCarreraByFacultadIdUseCaseImpl implements GetCarreraByFacultadIdUseCase {
    private final CarreraRepository repository;

    @Override
    public List<Carrera> getCarreraByFacultadId(Integer facultadId) {
        return repository.findAllByFacultadIdOrderByUniqueIdDesc(facultadId);
    }
}
