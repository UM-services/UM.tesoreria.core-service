package um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.permiso.domain.ports.in.GetAllPermisosUseCase;
import um.tesoreria.core.hexagonal.usuarios.permiso.domain.ports.in.GetPermisoByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.model.PermisoResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.ports.out.UsuarioPermisoCatalogoGateway;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UsuarioPermisoCatalogoGatewayAdapter implements UsuarioPermisoCatalogoGateway {

    private final GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    private final GetPermisoByIdUseCase getPermisoByIdUseCase;
    private final GetAllPermisosUseCase getAllPermisosUseCase;

    @Override
    public boolean existsUsuario(Long userId) {
        return getUsuarioByIdUseCase.getUsuarioById(userId).isPresent();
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
