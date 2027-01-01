package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import java.util.List;
import java.util.Optional;

public interface ChequeraAlternativaRepository {

    List<ChequeraAlternativa> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);
    List<ChequeraAlternativa> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    Optional<ChequeraAlternativa> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId);
    List<ChequeraAlternativa> saveAll(List<ChequeraAlternativa> chequeraAlternativas);
    void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
            Long chequeraSerieId);

}
