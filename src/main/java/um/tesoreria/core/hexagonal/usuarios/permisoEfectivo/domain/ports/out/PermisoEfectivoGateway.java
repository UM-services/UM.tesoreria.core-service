package um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.out;

import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoOverride;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoPermiso;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoUsuario;

import java.util.List;
import java.util.Optional;

public interface PermisoEfectivoGateway {
    Optional<PermisoEfectivoUsuario> findUsuario(Long userId);

    List<Long> findRolIdsByUserId(Long userId);

    List<PermisoEfectivoPermiso> findPermisosByRolId(Long rolId);

    List<PermisoEfectivoOverride> findOverridesByUserId(Long userId);
}
