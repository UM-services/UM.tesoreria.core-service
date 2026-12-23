package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraSerieReemplazoEntity;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaChequeraSerieReemplazoRepository extends JpaRepository<ChequeraSerieReemplazoEntity, Long> {
    Optional<ChequeraSerieReemplazoEntity> findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    List<ChequeraSerieReemplazoEntity> findAllByPersonaIdAndDocumentoIdAndLectivoId(
            BigDecimal personaId, Integer documentoId, Integer lectivoId);
    void deleteByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    List<ChequeraSerieReemplazoEntity> findAllByFacultadIdInAndTipoChequeraIdInAndChequeraSerieIdIn(
            Collection<Integer> facultadIds, Collection<Integer> tipoChequeraIds, Collection<Long> chequeraSerieIds);
}
