package um.tesoreria.core.hexagonal.modulo.domain.ports.in;

import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;
import java.util.Optional;

public interface GetModuloByIdUseCase {
    Optional<Modulo> getModuloById(Integer moduloId);
}
