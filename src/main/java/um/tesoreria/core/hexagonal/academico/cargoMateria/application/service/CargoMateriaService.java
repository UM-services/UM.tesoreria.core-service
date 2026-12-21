package um.tesoreria.core.hexagonal.academico.cargoMateria.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.model.CargoMateria;
import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.ports.in.GetAllCargoMateriaUseCase;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CargoMateriaService {

    private final GetAllCargoMateriaUseCase getAllCargoMateriaUseCase;

    public List<CargoMateria> findAll() {
        return getAllCargoMateriaUseCase.getAllCargoMateria();
    }
}
