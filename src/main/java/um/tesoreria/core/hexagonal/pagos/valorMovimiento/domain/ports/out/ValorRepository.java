package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.Valor;

import java.util.List;
import java.util.Optional;

public interface ValorRepository {

    List<Valor> findAll();

    Optional<Valor> findById(Integer valorId);
}
