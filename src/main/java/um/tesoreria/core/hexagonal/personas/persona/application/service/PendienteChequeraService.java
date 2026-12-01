package um.tesoreria.core.hexagonal.personas.persona.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PendienteChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindPendientesGradoUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindPendientesPreuniversitarioUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PendienteChequeraService {

    private final FindPendientesGradoUseCase findPendientesGradoUseCase;
    private final FindPendientesPreuniversitarioUseCase findPendientesPreuniversitarioUseCase;

    public List<PendienteChequera> grado(Integer facultadId, Integer lectivoId, Integer geograficaId,
                                         Integer curso) {
        return findPendientesGradoUseCase.findPendientes(facultadId, lectivoId, geograficaId, curso);
    }

    public List<PendienteChequera> preuniversitario(Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return findPendientesPreuniversitarioUseCase.findPendientes(facultadId, lectivoId, geograficaId);
    }

}
