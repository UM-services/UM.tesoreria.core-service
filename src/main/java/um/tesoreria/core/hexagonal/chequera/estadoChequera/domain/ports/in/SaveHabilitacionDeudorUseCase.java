package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudorSolicitud;

public interface SaveHabilitacionDeudorUseCase {

    HabilitacionDeudor save(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                            HabilitacionDeudorSolicitud solicitud);
}
