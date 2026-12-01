package um.tesoreria.core.hexagonal.personas.persona.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.DeudorChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindDeudoresDetalleUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeudorChequeraService {

    private final FindDeudoresDetalleUseCase findDeudoresDetalleUseCase;

    public List<DeudorChequera> detalle(Integer facultadId, Integer lectivoId, Integer geograficaId,
                                        Integer cuotas, Integer tipoChequeraId) {
        return findDeudoresDetalleUseCase.findDeudores(facultadId, lectivoId, geograficaId, cuotas, tipoChequeraId);
    }

}
