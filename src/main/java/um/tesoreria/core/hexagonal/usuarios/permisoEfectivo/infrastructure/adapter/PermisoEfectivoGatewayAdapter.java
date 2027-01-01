package um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoOverride;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoPermiso;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoUsuario;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.out.PermisoEfectivoGateway;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.in.GetRolPermisosByRolIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.ports.in.GetUsuarioPermisosByUserIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.ports.in.GetUsuarioRolesByUserIdUseCase;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PermisoEfectivoGatewayAdapter implements PermisoEfectivoGateway {

    private final GetUsuarioRolesByUserIdUseCase getUsuarioRolesByUserIdUseCase;
    private final GetRolPermisosByRolIdUseCase getRolPermisosByRolIdUseCase;
    private final GetUsuarioPermisosByUserIdUseCase getUsuarioPermisosByUserIdUseCase;
    private final GetUsuarioByIdUseCase getUsuarioByIdUseCase;

    @Override
    public Optional<PermisoEfectivoUsuario> findUsuario(Long userId) {
        return getUsuarioByIdUseCase.getUsuarioById(userId)
                .map(usuario -> PermisoEfectivoUsuario.builder()
                        .userId(usuario.getUserId())
                        .administrador(usuario.getAdministrador())
                        .imprimeChequera(usuario.getImprimeChequera())
                        .numeroOpManual(usuario.getNumeroOpManual())
                        .habilitaOpEliminacion(usuario.getHabilitaOpEliminacion())
                        .eliminaChequera(usuario.getEliminaChequera())
                        .modificaChequera(usuario.getModificaChequera())
                        .build());
    }

    @Override
    public List<Long> findRolIdsByUserId(Long userId) {
        return getUsuarioRolesByUserIdUseCase.getByUserId(userId).stream()
                .map(usuarioRol -> usuarioRol.getRolId())
                .toList();
    }

    @Override
    public List<PermisoEfectivoPermiso> findPermisosByRolId(Long rolId) {
        return getRolPermisosByRolIdUseCase.getByRolId(rolId).stream()
                .map(rolPermiso -> {
                    var permiso = rolPermiso.getPermiso();
                    if (permiso == null) {
                        return new PermisoEfectivoPermiso(null, null);
                    }
                    return new PermisoEfectivoPermiso(permiso.getClave(), permiso.getActivo());
                })
                .toList();
    }

    @Override
    public List<PermisoEfectivoOverride> findOverridesByUserId(Long userId) {
        return getUsuarioPermisosByUserIdUseCase.getByUserId(userId).stream()
                .map(usuarioPermiso -> {
                    var permiso = usuarioPermiso.getPermiso();
                    PermisoEfectivoPermiso snapshot = permiso == null ? null
                            : new PermisoEfectivoPermiso(permiso.getClave(), permiso.getActivo());
                    return new PermisoEfectivoOverride(usuarioPermiso.getOtorgado(), snapshot);
                })
                .toList();
    }
}
