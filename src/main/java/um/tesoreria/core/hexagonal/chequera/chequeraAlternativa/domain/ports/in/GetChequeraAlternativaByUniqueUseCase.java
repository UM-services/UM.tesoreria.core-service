package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import java.util.Optional;

public interface GetChequeraAlternativaByUniqueUseCase {
    Optional<ChequeraAlternativa> getChequeraAlternativaByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId);
}
