package um.tesoreria.core.hexagonal.academico.cargoMateria.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.model.CargoMateria;
import java.util.List;

public interface GetAllCargoMateriaUseCase {
    List<CargoMateria> getAllCargoMateria();
}
