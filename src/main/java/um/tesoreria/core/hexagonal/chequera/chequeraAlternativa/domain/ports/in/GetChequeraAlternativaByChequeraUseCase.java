package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import java.util.List;

public interface GetChequeraAlternativaByChequeraUseCase {
    List<ChequeraAlternativa> getChequeraAlternativaByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);
}
