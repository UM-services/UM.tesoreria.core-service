package um.tesoreria.core.hexagonal.personas.persona.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PendienteChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindPendientesGradoUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PendienteChequeraService {

    private final FindPendientesGradoUseCase findPendientesGradoUseCase;

    public List<PendienteChequera> grado(Integer facultadId, Integer lectivoId, Integer geograficaId,
                                         Integer curso) {
        return findPendientesGradoUseCase.findPendientes(facultadId, lectivoId, geograficaId, curso);
    }

}
