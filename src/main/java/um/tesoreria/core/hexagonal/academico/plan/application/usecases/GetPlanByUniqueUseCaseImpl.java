package um.tesoreria.core.hexagonal.academico.plan.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.GetPlanByUniqueUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.out.PlanRepository;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetPlanByUniqueUseCaseImpl implements GetPlanByUniqueUseCase {
    private final PlanRepository repository;

    @Override
    public Optional<Plan> getPlanByUnique(Integer facultadId, Integer planId) {
        return repository.findByFacultadIdAndPlanId(facultadId, planId);
    }
}
