package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaPersonaEntity;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface JpaChequeraCuotaPersonaRepository extends JpaRepository<ChequeraCuotaPersonaEntity, Long> {
    Optional<ChequeraCuotaPersonaEntity> findTopByPersonaIdAndDocumentoIdAndFacultadIdAndAnhoAndMes(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer anho, Integer mes);
}
