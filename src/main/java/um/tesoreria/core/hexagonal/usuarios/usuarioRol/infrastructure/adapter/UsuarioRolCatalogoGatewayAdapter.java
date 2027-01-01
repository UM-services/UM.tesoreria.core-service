package um.tesoreria.core.hexagonal.usuarios.usuarioRol.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.in.GetAllRolesUseCase;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.in.GetRolByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model.RolResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.ports.out.UsuarioRolCatalogoGateway;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UsuarioRolCatalogoGatewayAdapter implements UsuarioRolCatalogoGateway {

    private final GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    private final GetRolByIdUseCase getRolByIdUseCase;
    private final GetAllRolesUseCase getAllRolesUseCase;

    @Override
    public boolean existsUsuario(Long userId) {
        return getUsuarioByIdUseCase.getUsuarioById(userId).isPresent();
    }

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
    public List<RolResumen> findAllRoles() {
        return getAllRolesUseCase.getAllRoles().stream()
                .map(rol -> RolResumen.builder()
                        .rolId(rol.getRolId())
                        .nombre(rol.getNombre())
                        .descripcion(rol.getDescripcion())
                        .aplicacion(rol.getAplicacion())
                        .activo(rol.getActivo())
                        .created(rol.getCreated())
                        .updated(rol.getUpdated())
                        .build())
                .toList();
    }
}
