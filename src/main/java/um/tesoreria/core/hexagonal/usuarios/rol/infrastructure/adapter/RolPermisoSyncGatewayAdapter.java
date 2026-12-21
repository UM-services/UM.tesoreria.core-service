package um.tesoreria.core.hexagonal.usuarios.rol.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.out.RolPermisoSyncGateway;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.in.RolPermisoSyncUseCase;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RolPermisoSyncGatewayAdapter implements RolPermisoSyncGateway {

    private final RolPermisoSyncUseCase rolPermisoSyncUseCase;

    @Override
    public List<Long> findPermisoIdsByRolId(Long rolId) {
        return rolPermisoSyncUseCase.findPermisoIdsByRolId(rolId);
    }

    @Override
    public void add(Long rolId, Long permisoId) {
        rolPermisoSyncUseCase.add(rolId, permisoId);
    }

    @Override
    public void remove(Long rolId, Long permisoId) {
        rolPermisoSyncUseCase.remove(rolId, permisoId);
    }
}
