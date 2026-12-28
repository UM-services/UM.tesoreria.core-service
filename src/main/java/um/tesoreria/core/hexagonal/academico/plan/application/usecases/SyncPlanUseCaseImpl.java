package um.tesoreria.core.hexagonal.academico.plan.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.SyncPlanUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.out.PlanRepository;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class SyncPlanUseCaseImpl implements SyncPlanUseCase {
    private final PlanRepository repository;

    @Override
    public boolean exists(Integer facultadId, Integer planId) {
        return repository.findByFacultadIdAndPlanId(facultadId, planId).isPresent();
    }

    @Override
    public void create(Integer facultadId, Integer planId, String nombre, OffsetDateTime fecha, byte publicar) {
        repository.save(Plan.builder().facultadId(facultadId).planId(planId).nombre(nombre)
                .fecha(fecha).publicar(publicar).build());
    }
}
