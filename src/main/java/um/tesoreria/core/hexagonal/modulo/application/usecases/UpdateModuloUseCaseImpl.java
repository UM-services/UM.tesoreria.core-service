package um.tesoreria.core.hexagonal.modulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.modulo.domain.ports.in.UpdateModuloUseCase;
import um.tesoreria.core.hexagonal.modulo.domain.ports.out.ModuloRepository;
import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;

@Component
@RequiredArgsConstructor
public class UpdateModuloUseCaseImpl implements UpdateModuloUseCase {
    private final ModuloRepository repository;

    @Override
    public Modulo updateModulo(Modulo modulo) {
        return repository.save(modulo);
    }
}
