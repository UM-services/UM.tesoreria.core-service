package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;

public interface FindHabilitacionDeudorUseCase {

    HabilitacionDeudor find(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
