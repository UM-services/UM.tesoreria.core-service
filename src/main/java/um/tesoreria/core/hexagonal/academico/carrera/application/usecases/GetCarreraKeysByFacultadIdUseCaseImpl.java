package um.tesoreria.core.hexagonal.academico.carrera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.CarreraKey;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraKeysByFacultadIdUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out.CarreraKeyRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetCarreraKeysByFacultadIdUseCaseImpl implements GetCarreraKeysByFacultadIdUseCase {

    private final CarreraKeyRepository repository;

    @Override
    public List<CarreraKey> getByFacultadId(Integer facultadId) {
        return repository.findAllByFacultadId(facultadId);
    }
}
