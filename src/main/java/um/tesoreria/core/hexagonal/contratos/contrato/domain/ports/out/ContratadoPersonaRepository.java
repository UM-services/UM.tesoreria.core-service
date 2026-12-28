package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratadoPersona;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ContratadoPersonaRepository {

    List<ContratadoPersona> findAll();

    Optional<ContratadoPersona> findByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId);

}
