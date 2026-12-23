package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratadoPersona;

import java.util.List;

public interface ContratadoPersonaRepository {

    List<ContratadoPersona> findAll();

}
