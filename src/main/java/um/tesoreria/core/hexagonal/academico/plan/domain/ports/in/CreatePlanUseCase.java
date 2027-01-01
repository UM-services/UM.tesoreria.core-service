package um.tesoreria.core.hexagonal.academico.plan.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;

public interface CreatePlanUseCase {
    Plan createPlan(Plan plan);
}
