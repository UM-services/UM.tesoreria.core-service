package um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.model.PermisoResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.model.UsuarioPermiso;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.infrastructure.web.dto.PermisoResumenResponse;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.infrastructure.web.dto.UsuarioPermisoResponse;

@Component
public class UsuarioPermisoDtoMapper {

    public UsuarioPermisoResponse toResponse(UsuarioPermiso domain) {
        if (domain == null) return null;
        return UsuarioPermisoResponse.builder()
                .usuarioPermisoId(domain.getUsuarioPermisoId())
                .userId(domain.getUserId())
                .permisoId(domain.getPermisoId())
                .otorgado(domain.getOtorgado())
                .created(domain.getCreated())
                .updated(domain.getUpdated())
                .permiso(toPermisoResponse(domain.getPermiso()))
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
