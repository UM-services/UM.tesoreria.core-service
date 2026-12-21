package um.tesoreria.core.hexagonal.personas.persona.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;

import java.util.List;

public interface PersonaKeyQueryUseCase {
    List<PersonaKey> findAllByUnifiedIn(List<String> keys, List<String> sortProperties);
}
