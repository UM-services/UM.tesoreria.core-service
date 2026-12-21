package um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.ports.out;

import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.model.PermisoResumen;

import java.util.List;
import java.util.Optional;

public interface UsuarioPermisoCatalogoGateway {
    boolean existsUsuario(Long userId);

    Optional<PermisoResumen> findPermiso(Long permisoId);

    List<PermisoResumen> findAllPermisos();
}
