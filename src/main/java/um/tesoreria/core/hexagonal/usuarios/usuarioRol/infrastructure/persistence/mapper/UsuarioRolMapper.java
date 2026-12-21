package um.tesoreria.core.hexagonal.usuarios.usuarioRol.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model.UsuarioRol;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.infrastructure.persistence.entity.UsuarioRolEntity;

@Component
public class UsuarioRolMapper {

    public UsuarioRol toDomain(UsuarioRolEntity entity) {
        if (entity == null) return null;
        return UsuarioRol.builder()
                .usuarioRolId(entity.getUsuarioRolId())
                .userId(entity.getUserId())
                .rolId(entity.getRolId())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public UsuarioRolEntity toEntity(UsuarioRol domain) {
        if (domain == null) return null;
        return UsuarioRolEntity.builder()
                .usuarioRolId(domain.getUsuarioRolId())
                .userId(domain.getUserId())
                .rolId(domain.getRolId())
                .build();
    }
}
