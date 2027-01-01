package um.tesoreria.core.hexagonal.contratos.contrato.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratadoPersona;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.GetAllContratadoPersonaUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratadoPersonaQueryService {

    private final GetAllContratadoPersonaUseCase useCase;

    public List<ContratadoPersona> findAll() {
        return useCase.getAllContratadoPersona();
    }

}
