package um.tesoreria.core.hexagonal.academico.plan.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.CreatePlanUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.out.PlanRepository;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;

@Component
@RequiredArgsConstructor
public class CreatePlanUseCaseImpl implements CreatePlanUseCase {
    private final PlanRepository repository;

    @Override
    public Plan createPlan(Plan plan) {
        return repository.save(plan);
    }
}
