package um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.out;

import java.util.List;

public interface RolPermisoSyncGateway {
    List<Long> findPermisoIdsByRolId(Long rolId);

    void add(Long rolId, Long permisoId);

    void remove(Long rolId, Long permisoId);
}
