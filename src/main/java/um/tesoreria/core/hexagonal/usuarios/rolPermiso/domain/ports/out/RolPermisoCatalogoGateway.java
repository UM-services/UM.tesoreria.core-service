package um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.out;

import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.PermisoResumen;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.RolResumen;

import java.util.List;
import java.util.Optional;

public interface RolPermisoCatalogoGateway {
    Optional<RolResumen> findRol(Long rolId);

    Optional<PermisoResumen> findPermiso(Long permisoId);

    List<PermisoResumen> findAllPermisos();
}
