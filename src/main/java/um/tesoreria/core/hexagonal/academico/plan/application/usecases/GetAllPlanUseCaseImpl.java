package um.tesoreria.core.hexagonal.academico.plan.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.GetAllPlanUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.out.PlanRepository;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllPlanUseCaseImpl implements GetAllPlanUseCase {
    private final PlanRepository repository;

    @Override
    public List<Plan> getAllPlan() {
        return repository.findAll();
    }
}
