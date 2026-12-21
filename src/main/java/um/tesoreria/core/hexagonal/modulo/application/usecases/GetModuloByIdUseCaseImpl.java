package um.tesoreria.core.hexagonal.modulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.modulo.domain.ports.in.GetModuloByIdUseCase;
import um.tesoreria.core.hexagonal.modulo.domain.ports.out.ModuloRepository;
import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetModuloByIdUseCaseImpl implements GetModuloByIdUseCase {
    private final ModuloRepository repository;

    @Override
    public Optional<Modulo> getModuloById(Integer moduloId) {
        return repository.findById(moduloId);
    }
}
