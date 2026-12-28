package um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.model.ChequeraEliminada;

import java.util.Optional;

public interface ChequeraEliminadaRepository {

    Optional<ChequeraEliminada> findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId,
                                                                                    Integer tipoChequeraId,
                                                                                    Long chequeraSerieId);
    ChequeraEliminada save(ChequeraEliminada chequeraEliminada);

}
