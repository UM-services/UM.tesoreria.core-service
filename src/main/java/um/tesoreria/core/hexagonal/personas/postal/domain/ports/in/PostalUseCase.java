package um.tesoreria.core.hexagonal.personas.postal.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.postal.domain.model.Postal;

public interface PostalUseCase {

    Postal findByCodigopostal(Integer codigopostal);

}
