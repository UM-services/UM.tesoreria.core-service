package um.tesoreria.core.hexagonal.academico.plan.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import java.util.Optional;

public interface GetPlanByUniqueUseCase {
    Optional<Plan> getPlanByUnique(Integer facultadId, Integer planId);
}
