package um.tesoreria.core.hexagonal.usuarios.usuarioRol.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model.RolResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model.UsuarioRol;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.ports.in.GetUsuarioRolesByUserIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.ports.out.UsuarioRolCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.ports.out.UsuarioRolRepository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetUsuarioRolesByUserIdUseCaseImpl implements GetUsuarioRolesByUserIdUseCase {

    private final UsuarioRolRepository repository;
    private final UsuarioRolCatalogoGateway catalogoGateway;

    @Override
    public List<UsuarioRol> getByUserId(Long userId) {
        List<UsuarioRol> asignaciones = repository.findAllByUserId(userId);
        if (asignaciones.isEmpty()) {
            return asignaciones;
        }
        Map<Long, RolResumen> roles = catalogoGateway.findAllRoles().stream()
                .filter(rol -> rol.getRolId() != null)
                .collect(Collectors.toMap(RolResumen::getRolId, Function.identity(), (a, b) -> a));
        for (UsuarioRol asignacion : asignaciones) {
            if (asignacion.getRolId() != null) {
                asignacion.setRol(roles.get(asignacion.getRolId()));
            }
        }
        return asignaciones;
    }
}
