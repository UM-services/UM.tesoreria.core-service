package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratadoPersona;

import java.util.List;

public interface GetAllContratadoPersonaUseCase {

    List<ContratadoPersona> getAllContratadoPersona();

}
