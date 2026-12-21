package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieControl;

import java.util.Optional;

public interface ChequeraSerieControlRepository {

    Optional<ChequeraSerieControl> findTopByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(Integer facultadId,
                                                                                                  Integer tipoChequeraId);

    Optional<ChequeraSerieControl> findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId,
                                                                                      Integer tipoChequeraId,
                                                                                      Long chequeraSerieId);

    Optional<ChequeraSerieControl> findFirstByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDescForUpdate(
            Integer facultadId, Integer tipoChequeraId);

    Optional<ChequeraSerieControl> findByChequeraSerieControlId(Long chequeraSerieControlId);

    boolean existsByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
                                                                 Long chequeraSerieId);

    ChequeraSerieControl save(ChequeraSerieControl chequeraSerieControl);

    ChequeraSerieControl saveAndFlush(ChequeraSerieControl chequeraSerieControl);

}
