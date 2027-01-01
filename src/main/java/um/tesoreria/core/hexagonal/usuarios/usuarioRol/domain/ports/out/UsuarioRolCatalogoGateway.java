package um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.ports.out;

import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model.RolResumen;

import java.util.List;
import java.util.Optional;

public interface UsuarioRolCatalogoGateway {
    boolean existsUsuario(Long userId);

    Optional<RolResumen> findRol(Long rolId);

    List<RolResumen> findAllRoles();
}
