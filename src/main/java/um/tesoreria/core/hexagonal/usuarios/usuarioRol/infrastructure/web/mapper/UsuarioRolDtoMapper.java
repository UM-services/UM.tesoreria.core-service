package um.tesoreria.core.hexagonal.usuarios.usuarioRol.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model.RolResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model.UsuarioRol;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.infrastructure.web.dto.RolResumenResponse;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.infrastructure.web.dto.UsuarioRolRequest;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.infrastructure.web.dto.UsuarioRolResponse;

@Component
public class UsuarioRolDtoMapper {

    public UsuarioRol toDomain(UsuarioRolRequest request) {
        if (request == null) return null;
        return UsuarioRol.builder()
                .userId(request.getUserId())
                .rolId(request.getRolId())
                .build();
    }

    public UsuarioRolResponse toResponse(UsuarioRol domain) {
        if (domain == null) return null;
        return UsuarioRolResponse.builder()
                .usuarioRolId(domain.getUsuarioRolId())
                .userId(domain.getUserId())
                .rolId(domain.getRolId())
                .created(domain.getCreated())
                .updated(domain.getUpdated())
                .rol(toRolResponse(domain.getRol()))
                .build();
    }

    private RolResumenResponse toRolResponse(RolResumen rol) {
        if (rol == null) return null;
        return RolResumenResponse.builder()
                .rolId(rol.getRolId())
                .nombre(rol.getNombre())
                .descripcion(rol.getDescripcion())
                .aplicacion(rol.getAplicacion())
                .activo(rol.getActivo())
                .created(rol.getCreated())
                .updated(rol.getUpdated())
                .build();
    }
}
