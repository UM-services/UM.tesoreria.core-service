package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity.ContratadoPersonaEntity;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface JpaContratadoPersonaRepository extends JpaRepository<ContratadoPersonaEntity, String> {

    Optional<ContratadoPersonaEntity> findFirstByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId);

}
