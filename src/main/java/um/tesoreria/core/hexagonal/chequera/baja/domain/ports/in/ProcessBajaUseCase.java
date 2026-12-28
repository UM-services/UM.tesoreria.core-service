package um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaProceso;

public interface ProcessBajaUseCase {
    Boolean undoBaja(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    Boolean makeBaja(BajaProceso baja);
}
