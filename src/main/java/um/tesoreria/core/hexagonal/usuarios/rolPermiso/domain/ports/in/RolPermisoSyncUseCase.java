package um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.in;

import java.util.List;

public interface RolPermisoSyncUseCase {
    List<Long> findPermisoIdsByRolId(Long rolId);

    void add(Long rolId, Long permisoId);

    void remove(Long rolId, Long permisoId);
}
