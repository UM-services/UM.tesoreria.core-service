package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraTotalReemplazoEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaChequeraTotalReemplazoRepository extends JpaRepository<ChequeraTotalReemplazoEntity, Long> {
    Optional<ChequeraTotalReemplazoEntity> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId);
    List<ChequeraTotalReemplazoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
