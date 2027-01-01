package um.tesoreria.core.hexagonal.modulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.modulo.domain.ports.in.CreateModuloUseCase;
import um.tesoreria.core.hexagonal.modulo.domain.ports.out.ModuloRepository;
import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;

@Component
@RequiredArgsConstructor
public class CreateModuloUseCaseImpl implements CreateModuloUseCase {
    private final ModuloRepository repository;

    @Override
    public Modulo createModulo(Modulo modulo) {
        return repository.save(modulo);
    }
}
