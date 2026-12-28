package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.infrastructure.persistence.entity.ChequeraAlternativaEntity;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaChequeraAlternativaRepository extends JpaRepository<ChequeraAlternativaEntity, Long> {

    List<ChequeraAlternativaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);

    List<ChequeraAlternativaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Optional<ChequeraAlternativaEntity> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId);

    void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
            Long chequeraSerieId);

}
