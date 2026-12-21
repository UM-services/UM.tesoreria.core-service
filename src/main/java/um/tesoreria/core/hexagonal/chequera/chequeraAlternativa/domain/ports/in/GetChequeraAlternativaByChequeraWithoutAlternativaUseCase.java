package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import java.util.List;

public interface GetChequeraAlternativaByChequeraWithoutAlternativaUseCase {
    List<ChequeraAlternativa> getChequeraAlternativaByChequeraWithoutAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
