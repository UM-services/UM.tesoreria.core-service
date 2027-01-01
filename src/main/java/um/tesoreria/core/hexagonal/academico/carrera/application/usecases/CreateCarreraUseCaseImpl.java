package um.tesoreria.core.hexagonal.academico.carrera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.CreateCarreraUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out.CarreraRepository;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;

@Component
@RequiredArgsConstructor
public class CreateCarreraUseCaseImpl implements CreateCarreraUseCase {
    private final CarreraRepository repository;

    @Override
    public Carrera createCarrera(Carrera carrera) {
        return repository.save(carrera);
    }
}
