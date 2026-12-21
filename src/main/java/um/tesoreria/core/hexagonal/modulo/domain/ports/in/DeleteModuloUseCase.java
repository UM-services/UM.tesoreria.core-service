package um.tesoreria.core.hexagonal.modulo.domain.ports.in;

import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;

public interface DeleteModuloUseCase {
    void deleteModulo(Integer moduloId);
}
