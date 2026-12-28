package um.tesoreria.core.hexagonal.academico.cargoMateria.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.ports.in.GetAllCargoMateriaUseCase;
import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.ports.out.CargoMateriaRepository;
import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.model.CargoMateria;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllCargoMateriaUseCaseImpl implements GetAllCargoMateriaUseCase {
    private final CargoMateriaRepository repository;

    @Override
    public List<CargoMateria> getAllCargoMateria() {
        return repository.findAll();
    }
}
