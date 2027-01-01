package um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.DomicilioKey;

import java.util.List;

public interface GetAllDomiciliosByUnifiedsUseCase {
    List<DomicilioKey> getAllByUnifieds(List<String> unifieds);
}
