package um.tesoreria.core.hexagonal.academico.plan.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import java.util.List;

public interface SaveAllPlanUseCase {
    List<Plan> saveAllPlan(List<Plan> plans);
}
