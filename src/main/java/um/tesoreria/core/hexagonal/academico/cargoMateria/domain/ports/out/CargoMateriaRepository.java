package um.tesoreria.core.hexagonal.academico.cargoMateria.domain.ports.out;

import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.model.CargoMateria;
import java.util.List;
import java.util.Optional;

public interface CargoMateriaRepository {
    List<CargoMateria> findAll();
    Optional<CargoMateria> findById(Integer cargomateriaId);
}
