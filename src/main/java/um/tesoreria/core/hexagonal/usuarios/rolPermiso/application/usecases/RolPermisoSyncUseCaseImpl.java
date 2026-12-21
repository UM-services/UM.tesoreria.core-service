package um.tesoreria.core.hexagonal.usuarios.rolPermiso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.RolPermiso;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.in.RolPermisoSyncUseCase;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.out.RolPermisoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RolPermisoSyncUseCaseImpl implements RolPermisoSyncUseCase {

    private final RolPermisoRepository rolPermisoRepository;

    @Override
    public List<Long> findPermisoIdsByRolId(Long rolId) {
        return rolPermisoRepository.findAllByRolId(rolId).stream()
                .map(RolPermiso::getPermisoId)
                .toList();
    }

    @Override
    public void add(Long rolId, Long permisoId) {
        rolPermisoRepository.save(RolPermiso.builder()
                .rolId(rolId)
                .permisoId(permisoId)
                .build());
    }

    @Override
    public void remove(Long rolId, Long permisoId) {
        rolPermisoRepository.deleteByRolIdAndPermisoId(rolId, permisoId);
    }
}
