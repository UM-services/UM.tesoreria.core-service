package um.tesoreria.core.hexagonal.academico.plan.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.academico.plan.infrastructure.persistence.entity.PlanEntity;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaPlanRepository extends JpaRepository<PlanEntity, Long> {

    List<PlanEntity> findAllByFacultadId(Integer facultadId);

    Optional<PlanEntity> findByFacultadIdAndPlanId(Integer facultadId, Integer planId);

}
