package um.tesoreria.core.hexagonal.personas.persona.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDeuda;

import java.math.BigDecimal;

public interface GetDeudaPersonaUseCase {
    PersonaDeuda deudaByPersona(BigDecimal personaId, Integer documentoId);
    PersonaDeuda deudaByPersonaExtended(BigDecimal personaId, Integer documentoId);
}
