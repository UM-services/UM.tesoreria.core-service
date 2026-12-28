package um.tesoreria.core.hexagonal.personas.persona.domain.ports.in;

import java.math.BigDecimal;

public interface SpoterPersonaUseCase {
    void ensurePersona(BigDecimal personaId, Integer documentoId, String apellido, String nombre);
}
