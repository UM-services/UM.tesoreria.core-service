package um.tesoreria.core.hexagonal.academico.plan.domain.ports.out;

import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import java.util.List;
import java.util.Optional;

public interface PlanRepository {

    List<Plan> findAll();
    List<Plan> findAllByFacultadId(Integer facultadId);
    Optional<Plan> findByFacultadIdAndPlanId(Integer facultadId, Integer planId);
    Plan save(Plan plan);
    List<Plan> saveAll(List<Plan> plans);

}
