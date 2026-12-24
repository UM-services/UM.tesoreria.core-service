package um.tesoreria.core.hexagonal.contratos.contrato.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratadoPersona;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.GetAllContratadoPersonaUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratadoPersonaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetAllContratadoPersonaUseCaseImpl implements GetAllContratadoPersonaUseCase {

    private final ContratadoPersonaRepository repository;

    @Override
    public List<ContratadoPersona> getAllContratadoPersona() {
        return repository.findAll();
    }

    @Override
    public Optional<ContratadoPersona> findByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId) {
        return repository.findByPersonaIdAndDocumentoId(personaId, documentoId);
    }

}
