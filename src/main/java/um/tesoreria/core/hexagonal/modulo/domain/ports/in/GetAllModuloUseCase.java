package um.tesoreria.core.hexagonal.modulo.domain.ports.in;

import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;
import java.util.List;

public interface GetAllModuloUseCase {
    List<Modulo> getAllModulo();
}
