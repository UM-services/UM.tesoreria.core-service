package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratadoPersona;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface GetAllContratadoPersonaUseCase {

    List<ContratadoPersona> getAllContratadoPersona();

    Optional<ContratadoPersona> findByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId);

}
