package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;

import java.util.List;
import java.util.Optional;

/** Consultas y bloqueo pesimista que necesita la P.A. automática. */
public interface FindChequeraCuotasPoliticaUseCase {

    List<ChequeraCuota> findAllPoliticaBySeries(Integer facultadId, Integer tipoChequeraId,
                                                List<Long> chequeraSerieIds, Integer alternativaId);

    Optional<ChequeraCuota> findByChequeraCuotaIdForUpdate(Long chequeraCuotaId);
}
