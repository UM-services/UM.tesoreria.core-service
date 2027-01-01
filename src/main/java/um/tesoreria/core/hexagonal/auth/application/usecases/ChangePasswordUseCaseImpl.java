package um.tesoreria.core.hexagonal.auth.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuth;
import um.tesoreria.core.hexagonal.auth.domain.ports.in.ChangePasswordUseCase;
import um.tesoreria.core.hexagonal.auth.domain.ports.out.UsuarioAuthRepository;
import um.tesoreria.core.security.PasswordHasher;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChangePasswordUseCaseImpl implements ChangePasswordUseCase {

    private final UsuarioAuthRepository usuarioAuthRepository;
    private final PasswordHasher passwordHasher;

    @Override
    public UsuarioAuth changePassword(Long userId, String login, String currentPassword, String newPassword, String reClaveNueva, String nombre) {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("ERROR: Falta CLAVE . . .");
        }

        if (reClaveNueva != null && !newPassword.trim().equals(reClaveNueva.trim())) {
            throw new IllegalArgumentException("ERROR: Claves NO Coinciden");
        }

        UsuarioAuth usuario = null;
        if (userId != null) {
            usuario = usuarioAuthRepository.findById(userId).orElse(null);
        }
        if (usuario == null && login != null && !login.trim().isEmpty()) {
            usuario = usuarioAuthRepository.findByLogin(login.trim()).orElse(null);
        }

        if (usuario == null) {
            log.warn("Intento de cambio de clave para usuario inexistente. userId: {}, login: {}", userId, login);
            throw new IllegalArgumentException("ERROR: Usuario NO Encontrado");
        }

        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("ERROR: Falta Clave Anterior");
        }
        String dbPassword = usuario.getPassword() != null ? usuario.getPassword().trim() : "";
        if (!passwordHasher.matches(currentPassword.trim(), dbPassword)) {
            log.warn("Clave anterior incorrecta para usuario: {}", usuario.getLogin());
            throw new IllegalArgumentException("ERROR: Usuario NO Autenticado");
        }

        String newHashed = passwordHasher.encode(newPassword.trim());
        String newNombre = (nombre != null && !nombre.trim().isEmpty()) ? nombre.trim() : null;
        usuario.setPassword(newHashed);
        if (newNombre != null) {
            usuario.setNombre(newNombre);
        }
        usuario.setDebeCambiarClave((byte) 0);

        log.info("Cambio de clave exitoso para usuario: {}", usuario.getLogin());
        usuarioAuthRepository.updateCredentials(usuario.getUserId(), newHashed, newNombre);
        return usuario;
    }
}
