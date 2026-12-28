package um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.PermisoResumen;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.RolPermiso;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.RolResumen;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.web.dto.PermisoResumenResponse;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.web.dto.RolPermisoRequest;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.web.dto.RolPermisoResponse;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.web.dto.RolResumenResponse;

@Component
public class RolPermisoDtoMapper {

    public RolPermiso toDomain(RolPermisoRequest request) {
        if (request == null) return null;
        return RolPermiso.builder()
                .rolId(request.getRolId())
                .permisoId(request.getPermisoId())
                .build();
    }

    public RolPermisoResponse toResponse(RolPermiso domain) {
        if (domain == null) return null;
        return RolPermisoResponse.builder()
                .rolPermisoId(domain.getRolPermisoId())
                .rolId(domain.getRolId())
                .permisoId(domain.getPermisoId())
                .created(domain.getCreated())
                .updated(domain.getUpdated())
                .rol(toRolResponse(domain.getRol()))
                .permiso(toPermisoResponse(domain.getPermiso()))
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

    private PermisoResumenResponse toPermisoResponse(PermisoResumen permiso) {
        if (permiso == null) return null;
        return PermisoResumenResponse.builder()
                .permisoId(permiso.getPermisoId())
                .clave(permiso.getClave())
                .descripcion(permiso.getDescripcion())
                .modulo(permiso.getModulo())
                .aplicacion(permiso.getAplicacion())
                .activo(permiso.getActivo())
                .created(permiso.getCreated())
                .updated(permiso.getUpdated())
                .build();
    }
}
