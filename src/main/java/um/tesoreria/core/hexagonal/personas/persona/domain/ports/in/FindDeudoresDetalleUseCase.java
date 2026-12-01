package um.tesoreria.core.hexagonal.personas.persona.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.DeudorChequera;

import java.util.List;

public interface FindDeudoresDetalleUseCase {

    List<DeudorChequera> findDeudores(Integer facultadId, Integer lectivoId, Integer geograficaId,
                                      Integer cuotas, Integer tipoChequeraId);

}
