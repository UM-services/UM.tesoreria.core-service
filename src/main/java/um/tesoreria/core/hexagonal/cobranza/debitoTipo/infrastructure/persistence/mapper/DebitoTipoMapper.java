package um.tesoreria.core.hexagonal.cobranza.debitoTipo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.model.DebitoTipo;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.infrastructure.persistence.entity.DebitoTipoEntity;

@Component
public class DebitoTipoMapper {

    public DebitoTipo toDomain(DebitoTipoEntity entity) {
        if (entity == null) return null;
        return DebitoTipo.builder()
                .debitoTipoId(entity.getDebitoTipoId())
                .nombre(entity.getNombre())
                .build();
    }

    public DebitoTipoEntity toEntity(DebitoTipo domain) {
        if (domain == null) return null;
        DebitoTipoEntity entity = new DebitoTipoEntity();
        entity.setDebitoTipoId(domain.getDebitoTipoId());
        entity.setNombre(domain.getNombre());
        return entity;
    }
}
