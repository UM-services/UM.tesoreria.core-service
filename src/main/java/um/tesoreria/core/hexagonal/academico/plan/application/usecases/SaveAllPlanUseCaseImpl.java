package um.tesoreria.core.hexagonal.academico.plan.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.SaveAllPlanUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.out.PlanRepository;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SaveAllPlanUseCaseImpl implements SaveAllPlanUseCase {
    private final PlanRepository repository;

    @Override
    public List<Plan> saveAllPlan(List<Plan> plans) {
        return repository.saveAll(plans);
    }
}
