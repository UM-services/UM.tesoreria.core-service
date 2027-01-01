package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraClaseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaChequeraClaseRepository extends JpaRepository<ChequeraClaseEntity, Long> {
    Optional<ChequeraClaseEntity> findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoIdAndClaseChequeraIdIn(
            Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId, List<Integer> clases);
    Optional<ChequeraClaseEntity> findTopByFacultadIdAndPersonaIdAndDocumentoIdAndClaseChequeraIdAndLectivoIdLessThanEqualOrderByLectivoIdDesc(
            Integer facultadId, BigDecimal personaId, Integer documentoId, Integer claseChequeraId, Integer lectivoId);
}
