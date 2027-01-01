package um.tesoreria.core.hexagonal.academico.carrera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraByUniqueIdUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out.CarreraRepository;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetCarreraByUniqueIdUseCaseImpl implements GetCarreraByUniqueIdUseCase {
    private final CarreraRepository repository;

    @Override
    public Optional<Carrera> getCarreraByUniqueId(Long uniqueId) {
        return repository.findByUniqueId(uniqueId);
    }
}
