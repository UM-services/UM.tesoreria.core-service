package um.tesoreria.core.hexagonal.personas.persona.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import java.math.BigDecimal;
import java.util.Optional;

public interface GetPersonaByUniqueUseCase {
    Persona findByUnique(BigDecimal personaId, Integer documentoId);

    Optional<Persona> findOptionalByUnique(BigDecimal personaId, Integer documentoId);
}
