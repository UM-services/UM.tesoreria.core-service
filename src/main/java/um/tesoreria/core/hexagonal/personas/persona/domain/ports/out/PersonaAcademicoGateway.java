package um.tesoreria.core.hexagonal.personas.persona.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaCarrera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaCarreraChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaPlan;

import java.util.List;

public interface PersonaAcademicoGateway {

    List<PersonaCarreraChequera> findCarreraChequeraByCurso(Integer facultadId, Integer lectivoId,
                                                           Integer geograficaId, Integer claseChequeraId, Integer curso);

    List<PersonaPlan> findPlanesByFacultadId(Integer facultadId);

    List<PersonaCarrera> findCarrerasByFacultadId(Integer facultadId);

}
