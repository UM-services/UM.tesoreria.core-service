package um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in;

import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;

import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * Operaciones de autenticación sobre el usuario: lecturas por id/login/clave hasheada y
 * actualizaciones dirigidas de last_log y credenciales.
 */
public interface UsuarioAuthUseCase {

    Optional<Usuario> findById(Long userId);

    Optional<Usuario> findByLogin(String login);

    Optional<Usuario> findByPassword(String password);

    void updateLastLog(Long userId, OffsetDateTime lastLog);

    void updateCredentials(Long userId, String password, String nombre);

}
