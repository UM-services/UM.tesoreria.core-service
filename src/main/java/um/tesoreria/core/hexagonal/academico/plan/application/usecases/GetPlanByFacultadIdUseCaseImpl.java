package um.tesoreria.core.hexagonal.academico.plan.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.GetPlanByFacultadIdUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.out.PlanRepository;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPlanByFacultadIdUseCaseImpl implements GetPlanByFacultadIdUseCase {
    private final PlanRepository repository;

    @Override
    public List<Plan> getPlanByFacultadId(Integer facultadId) {
        return repository.findAllByFacultadId(facultadId);
    }
}
