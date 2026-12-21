package um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadPersona;

import java.math.BigDecimal;
import java.util.List;

public interface GetFacultadPersonasByPersonaUseCase {

    List<FacultadPersona> getByPersona(BigDecimal personaId, Integer documentoId, Integer lectivoId);
}
