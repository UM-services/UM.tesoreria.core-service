package um.tesoreria.core.hexagonal.personas.persona.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;

import java.math.BigDecimal;

public interface CreatePersonaReservaVacanteUseCase {

    Persona create(Request request);

    record Request(BigDecimal personaId, Integer documentoId, String apellido, String nombre) {
    }
}
