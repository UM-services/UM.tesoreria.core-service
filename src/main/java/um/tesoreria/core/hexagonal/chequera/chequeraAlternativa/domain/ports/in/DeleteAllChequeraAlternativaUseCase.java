package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;

public interface DeleteAllChequeraAlternativaUseCase {
    void deleteAllChequeraAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
