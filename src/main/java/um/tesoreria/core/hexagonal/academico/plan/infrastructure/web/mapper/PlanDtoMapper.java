package um.tesoreria.core.hexagonal.academico.plan.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import um.tesoreria.core.hexagonal.academico.plan.infrastructure.web.dto.PlanResponse;

@Component
public class PlanDtoMapper {

    public PlanResponse toResponse(Plan domain) {
        if (domain == null) return null;
        return PlanResponse.builder()
                .uniqueId(domain.getUniqueId())
                .facultadId(domain.getFacultadId())
                .planId(domain.getPlanId())
                .nombre(domain.getNombre())
                .fecha(domain.getFecha())
                .publicar(domain.getPublicar())
                .build();
    }
}
