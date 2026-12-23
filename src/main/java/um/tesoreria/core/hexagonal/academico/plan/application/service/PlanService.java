package um.tesoreria.core.hexagonal.academico.plan.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.academico.plan.application.exception.PlanException;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final GetAllPlanUseCase getAllPlanUseCase;
    private final GetPlanByFacultadIdUseCase getPlanByFacultadIdUseCase;
    private final GetPlanByUniqueUseCase getPlanByUniqueUseCase;
    private final CreatePlanUseCase createPlanUseCase;
    private final SaveAllPlanUseCase saveAllPlanUseCase;

    public List<Plan> findAll() {
        return getAllPlanUseCase.getAllPlan();
    }

    public List<Plan> findAllByFacultadId(Integer facultadId) {
        return getPlanByFacultadIdUseCase.getPlanByFacultadId(facultadId);
    }

    public Plan findByFacultadIdAndPlanId(Integer facultadId, Integer planId) {
        return getPlanByUniqueUseCase.getPlanByUnique(facultadId, planId)
                .orElseThrow(() -> new PlanException(facultadId, planId));
    }

    public Plan add(Plan plan) {
        return createPlanUseCase.createPlan(plan);
    }

    public List<Plan> saveAll(List<Plan> planes) {
        return saveAllPlanUseCase.saveAllPlan(planes);
    }
}
