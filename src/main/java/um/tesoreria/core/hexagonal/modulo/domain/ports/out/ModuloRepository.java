package um.tesoreria.core.hexagonal.modulo.domain.ports.out;

import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;
import java.util.List;
import java.util.Optional;

public interface ModuloRepository {
    List<Modulo> findAll();
    Optional<Modulo> findById(Integer moduloId);
    Modulo save(Modulo modulo);
    void deleteById(Integer moduloId);
}
