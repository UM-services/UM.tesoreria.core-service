package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.SpoterDataEntity;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface JpaSpoterDataRepository extends JpaRepository<SpoterDataEntity, Long> {
    Optional<SpoterDataEntity> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndGeograficaIdAndLectivoId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer geograficaId, Integer lectivoId);
}
