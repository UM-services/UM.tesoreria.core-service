package um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.DomicilioKey;

import java.util.List;

public interface DomicilioKeyRepository {
    List<DomicilioKey> findAllByUnifiedIn(List<String> keys);
}
