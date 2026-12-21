package um.tesoreria.core.hexagonal.modulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.modulo.domain.ports.in.DeleteModuloUseCase;
import um.tesoreria.core.hexagonal.modulo.domain.ports.out.ModuloRepository;
import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;

@Component
@RequiredArgsConstructor
public class DeleteModuloUseCaseImpl implements DeleteModuloUseCase {
    private final ModuloRepository repository;

    @Override
    public void deleteModulo(Integer moduloId) {
        repository.deleteById(moduloId);
    }
}
