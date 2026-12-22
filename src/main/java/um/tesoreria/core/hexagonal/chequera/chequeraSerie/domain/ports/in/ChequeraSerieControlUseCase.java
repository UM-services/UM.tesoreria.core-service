package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieControl;

import java.util.Optional;

public interface ChequeraSerieControlUseCase {

    ChequeraSerieControl findLastByTipoChequera(Integer facultadId, Integer tipoChequeraId);

    ChequeraSerieControl findByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Optional<ChequeraSerieControl> findOptionalByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    ChequeraSerieControl update(ChequeraSerieControl chequeraSerieControl, Long chequeraSerieControlId);

    ChequeraSerieControl add(ChequeraSerieControl chequeraSerieControl);

    ChequeraSerieControl addControl(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    ChequeraSerieControl updateControl(Long chequeraSerieControlId, Byte reemplazada, Integer facultadIdNueva,
                                       Integer tipoChequeraIdNueva, Long chequeraSerieIdNueva, Byte eliminada);

    Optional<Long> findLastChequeraSerieIdForUpdate(Integer facultadId, Integer tipoChequeraId);

    boolean existsByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    ChequeraSerieControl createReservation(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    ChequeraSerieControl markEliminada(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

}
