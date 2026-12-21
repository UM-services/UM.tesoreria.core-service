package um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.RolPermiso;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.persistence.entity.RolPermisoEntity;

@Component
public class RolPermisoMapper {

    public RolPermiso toDomain(RolPermisoEntity entity) {
        if (entity == null) return null;
        return RolPermiso.builder()
                .rolPermisoId(entity.getRolPermisoId())
                .rolId(entity.getRolId())
                .permisoId(entity.getPermisoId())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public RolPermisoEntity toEntity(RolPermiso domain) {
        if (domain == null) return null;
        return RolPermisoEntity.builder()
                .rolPermisoId(domain.getRolPermisoId())
                .rolId(domain.getRolId())
                .permisoId(domain.getPermisoId())
                .build();
    }
}
