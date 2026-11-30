package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraAlternativaReemplazoEntity;

import java.util.List;

@Repository
public interface JpaChequeraAlternativaReemplazoRepository
        extends JpaRepository<ChequeraAlternativaReemplazoEntity, Long> {

    List<ChequeraAlternativaReemplazoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

}
