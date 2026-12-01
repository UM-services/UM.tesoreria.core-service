package um.tesoreria.core.hexagonal.personas.persona.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.PendienteChequera;

import java.util.List;

public interface FindPendientesGradoUseCase {

    List<PendienteChequera> findPendientes(Integer facultadId, Integer lectivoId, Integer geograficaId,
                                           Integer curso);

}
