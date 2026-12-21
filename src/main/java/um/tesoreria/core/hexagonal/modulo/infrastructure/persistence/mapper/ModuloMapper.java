package um.tesoreria.core.hexagonal.modulo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;
import um.tesoreria.core.hexagonal.modulo.infrastructure.persistence.entity.ModuloEntity;

@Component
public class ModuloMapper {

    public Modulo toDomain(ModuloEntity entity) {
        if (entity == null) return null;
        return Modulo.builder()
                .moduloId(entity.getModuloId())
                .nombre(entity.getNombre())
                .build();
    }

    public ModuloEntity toEntity(Modulo domain) {
        if (domain == null) return null;
        ModuloEntity entity = new ModuloEntity();
        entity.setModuloId(domain.getModuloId());
        entity.setNombre(domain.getNombre());
        return entity;
    }
}
