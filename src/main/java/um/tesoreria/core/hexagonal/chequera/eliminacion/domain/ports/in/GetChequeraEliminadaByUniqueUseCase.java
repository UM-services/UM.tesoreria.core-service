package um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.model.ChequeraEliminada;

import java.util.Optional;

public interface GetChequeraEliminadaByUniqueUseCase {

    Optional<ChequeraEliminada> findByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

}
