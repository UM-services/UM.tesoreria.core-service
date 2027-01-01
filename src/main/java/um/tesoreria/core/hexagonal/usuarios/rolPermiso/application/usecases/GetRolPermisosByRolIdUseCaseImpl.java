package um.tesoreria.core.hexagonal.usuarios.rolPermiso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.PermisoResumen;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.RolPermiso;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.RolResumen;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.in.GetRolPermisosByRolIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.out.RolPermisoCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.out.RolPermisoRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetRolPermisosByRolIdUseCaseImpl implements GetRolPermisosByRolIdUseCase {

    private final RolPermisoRepository repository;
    private final RolPermisoCatalogoGateway catalogoGateway;

    @Override
    public List<RolPermiso> getByRolId(Long rolId) {
        List<RolPermiso> asignaciones = repository.findAllByRolId(rolId);
        if (asignaciones.isEmpty()) {
            return asignaciones;
        }
        Map<Long, RolResumen> roles = new HashMap<>();
        Map<Long, PermisoResumen> permisos = catalogoGateway.findAllPermisos().stream()
                .filter(permiso -> permiso.getPermisoId() != null)
                .collect(Collectors.toMap(PermisoResumen::getPermisoId, Function.identity(), (a, b) -> a));
        for (RolPermiso asignacion : asignaciones) {
            Long currentRolId = asignacion.getRolId();
            if (currentRolId != null) {
                if (!roles.containsKey(currentRolId)) {
                    roles.put(currentRolId, catalogoGateway.findRol(currentRolId).orElse(null));
                }
                asignacion.setRol(roles.get(currentRolId));
            }
            if (asignacion.getPermisoId() != null) {
                asignacion.setPermiso(permisos.get(asignacion.getPermisoId()));
            }
        }
        return asignaciones;
    }
}
