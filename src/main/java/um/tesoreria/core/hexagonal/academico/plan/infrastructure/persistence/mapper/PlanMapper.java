package um.tesoreria.core.hexagonal.academico.plan.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import um.tesoreria.core.hexagonal.academico.plan.infrastructure.persistence.entity.PlanEntity;

@Component
public class PlanMapper {

    public Plan toDomain(PlanEntity entity) {
        if (entity == null) return null;
        return Plan.builder()
                .uniqueId(entity.getUniqueId())
                .facultadId(entity.getFacultadId())
                .planId(entity.getPlanId())
                .nombre(entity.getNombre())
                .fecha(entity.getFecha())
                .publicar(entity.getPublicar())
                .build();
    }

    public PlanEntity toEntity(Plan domain) {
        if (domain == null) return null;
        PlanEntity entity = new PlanEntity();
        entity.setUniqueId(domain.getUniqueId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setPlanId(domain.getPlanId());
        entity.setNombre(domain.getNombre());
        entity.setFecha(domain.getFecha());
        entity.setPublicar(domain.getPublicar());
        return entity;
    }
}
