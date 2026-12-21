package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out;

import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ChequeraCuotaCore;

import java.util.List;
import java.util.Optional;

public interface ChequeraCuotaCorePort {

    Optional<ChequeraCuotaCore> findById(Long chequeraCuotaId);

    List<ChequeraCuotaCore> findPendientes(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                           Integer alternativaId);
}
