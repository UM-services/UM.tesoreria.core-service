package um.tesoreria.core.hexagonal.personas.persona.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFull;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaLegajoFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaPreInscripcionFacultad;

import java.math.BigDecimal;
import java.util.List;

public interface PersonaFacultadGateway {

    List<PersonaInscripcionFacultad> findInscriptosByCursoSinProvisoria(Integer facultadId, Integer lectivoId,
                                                                       Integer geograficaId, Integer curso);

    PersonaInscripcionFull findInscripcionFull(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                               Integer lectivoId);

    PersonaLegajoFacultad findLegajoByPersona(Integer facultadId, BigDecimal personaId, Integer documentoId);

    List<PersonaPreInscripcionFacultad> findPreInscriptos(Integer facultadId, Integer lectivoId,
                                                          Integer geograficaId);

}
