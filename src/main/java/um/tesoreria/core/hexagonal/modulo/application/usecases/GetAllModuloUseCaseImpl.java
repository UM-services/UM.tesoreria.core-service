package um.tesoreria.core.hexagonal.modulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.modulo.domain.ports.in.GetAllModuloUseCase;
import um.tesoreria.core.hexagonal.modulo.domain.ports.out.ModuloRepository;
import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllModuloUseCaseImpl implements GetAllModuloUseCase {
    private final ModuloRepository repository;

    @Override
    public List<Modulo> getAllModulo() {
        return repository.findAll();
    }
}
