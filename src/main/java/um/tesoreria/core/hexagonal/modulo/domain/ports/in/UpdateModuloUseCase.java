package um.tesoreria.core.hexagonal.modulo.domain.ports.in;

import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;

public interface UpdateModuloUseCase {
    Modulo updateModulo(Modulo modulo);
}
