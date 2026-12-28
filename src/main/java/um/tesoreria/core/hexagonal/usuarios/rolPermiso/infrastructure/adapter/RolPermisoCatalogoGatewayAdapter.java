package um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.permiso.domain.ports.in.GetAllPermisosUseCase;
import um.tesoreria.core.hexagonal.usuarios.permiso.domain.ports.in.GetPermisoByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.in.GetRolByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.PermisoResumen;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.RolResumen;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.out.RolPermisoCatalogoGateway;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RolPermisoCatalogoGatewayAdapter implements RolPermisoCatalogoGateway {

    private final GetRolByIdUseCase getRolByIdUseCase;
    private final GetPermisoByIdUseCase getPermisoByIdUseCase;
    private final GetAllPermisosUseCase getAllPermisosUseCase;

    @Override
    public Optional<RolResumen> findRol(Long rolId) {
        return getRolByIdUseCase.getRolById(rolId)
                .map(rol -> RolResumen.builder()
                        .rolId(rol.getRolId())
                        .nombre(rol.getNombre())
                        .descripcion(rol.getDescripcion())
                        .aplicacion(rol.getAplicacion())
                        .activo(rol.getActivo())
                        .created(rol.getCreated())
                        .updated(rol.getUpdated())
                        .build());
    }

    @Override
    public Optional<PermisoResumen> findPermiso(Long permisoId) {
        return getPermisoByIdUseCase.getPermisoById(permisoId)
                .map(permiso -> PermisoResumen.builder()
                        .permisoId(permiso.getPermisoId())
                        .clave(permiso.getClave())
                        .descripcion(permiso.getDescripcion())
                        .modulo(permiso.getModulo())
                        .aplicacion(permiso.getAplicacion())
                        .activo(permiso.getActivo())
                        .created(permiso.getCreated())
                        .updated(permiso.getUpdated())
                        .build());
    }

    @Override
    public List<PermisoResumen> findAllPermisos() {
        return getAllPermisosUseCase.getAllPermisos().stream()
                .map(permiso -> PermisoResumen.builder()
                        .permisoId(permiso.getPermisoId())
                        .clave(permiso.getClave())
                        .descripcion(permiso.getDescripcion())
                        .modulo(permiso.getModulo())
                        .aplicacion(permiso.getAplicacion())
                        .activo(permiso.getActivo())
                        .created(permiso.getCreated())
                        .updated(permiso.getUpdated())
                        .build())
                .toList();
    }
}
