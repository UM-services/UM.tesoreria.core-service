package um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.persistence.entity.ChequeraEliminadaEntity;

import java.util.Optional;

@Repository
public interface JpaChequeraEliminadaRepository extends JpaRepository<ChequeraEliminadaEntity, Long> {

    Optional<ChequeraEliminadaEntity> findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId,
                                                                                          Integer tipoChequeraId,
                                                                                          Long chequeraSerieId);

}
