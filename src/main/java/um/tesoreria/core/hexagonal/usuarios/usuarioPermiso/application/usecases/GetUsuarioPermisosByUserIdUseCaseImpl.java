package um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.model.PermisoResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.model.UsuarioPermiso;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.ports.in.GetUsuarioPermisosByUserIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.ports.out.UsuarioPermisoCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.ports.out.UsuarioPermisoRepository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetUsuarioPermisosByUserIdUseCaseImpl implements GetUsuarioPermisosByUserIdUseCase {

    private final UsuarioPermisoRepository repository;
    private final UsuarioPermisoCatalogoGateway catalogoGateway;

    @Override
    public List<UsuarioPermiso> getByUserId(Long userId) {
        List<UsuarioPermiso> overrides = repository.findAllByUserId(userId);
        if (overrides.isEmpty()) {
            return overrides;
        }
        Map<Long, PermisoResumen> permisos = catalogoGateway.findAllPermisos().stream()
                .filter(permiso -> permiso.getPermisoId() != null)
                .collect(Collectors.toMap(PermisoResumen::getPermisoId, Function.identity(), (a, b) -> a));
        for (UsuarioPermiso override : overrides) {
            if (override.getPermisoId() != null) {
                override.setPermiso(permisos.get(override.getPermisoId()));
            }
        }
        return overrides;
    }
}
