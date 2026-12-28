package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieControlEntity;

import java.util.Optional;

@Repository
public interface JpaChequeraSerieControlRepository extends JpaRepository<ChequeraSerieControlEntity, Long> {

    Optional<ChequeraSerieControlEntity> findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId,
                                                                                           Integer tipoChequeraId,
                                                                                           Long chequeraSerieId);

    Optional<ChequeraSerieControlEntity> findByChequeraSerieControlId(Long chequeraSerieControlId);

    Optional<ChequeraSerieControlEntity> findTopByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(
            Integer facultadId, Integer tipoChequeraId);

    boolean existsByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
                                                                 Long chequeraSerieId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ChequeraSerieControlEntity> findFirstByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(
            Integer facultadId, Integer tipoChequeraId);

}
