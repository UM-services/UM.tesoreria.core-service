package um.tesoreria.core.hexagonal.personas.persona.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFull;

import java.math.BigDecimal;

public interface GetInscripcionFullUseCase {
    PersonaInscripcionFull findInscripcionFull(Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId);
}
