package um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.entity.LegajoKeyEntity;

import java.util.List;

@Repository
public interface JpaLegajoKeyRepository extends JpaRepository<LegajoKeyEntity, String> {
    List<LegajoKeyEntity> findAllByUnifiedIn(List<String> keys);
    List<LegajoKeyEntity> findAllByFacultadIdAndUnifiedIn(Integer facultadId, List<String> keys);
}
