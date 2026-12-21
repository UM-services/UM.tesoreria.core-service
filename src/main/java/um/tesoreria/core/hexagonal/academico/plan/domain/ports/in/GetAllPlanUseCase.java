package um.tesoreria.core.hexagonal.academico.plan.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import java.util.List;

public interface GetAllPlanUseCase {
    List<Plan> getAllPlan();
}
