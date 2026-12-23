package um.tesoreria.core.hexagonal.personas.postal.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.postal.domain.model.Postal;

import java.util.Optional;

public interface PostalRepository {

    Optional<Postal> findByCodigopostal(Integer codigopostal);

}
