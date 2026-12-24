package um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BajaEmision;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Bajas vigentes consultadas por la emisión. */
public interface EmisionBajaGateway {

    Optional<BajaEmision> findDatosByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Set<Long> chequeraIdsConBaja(List<Long> chequeraIds);
}
