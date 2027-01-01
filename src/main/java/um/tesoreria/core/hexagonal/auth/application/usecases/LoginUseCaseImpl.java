package um.tesoreria.core.hexagonal.auth.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuth;
import um.tesoreria.core.hexagonal.auth.domain.ports.in.LoginUseCase;
import um.tesoreria.core.hexagonal.auth.domain.ports.out.UsuarioAuthRepository;
import um.tesoreria.core.security.PasswordHasher;

import java.time.OffsetDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoginUseCaseImpl implements LoginUseCase {

    private final UsuarioAuthRepository usuarioAuthRepository;
    private final PasswordHasher passwordHasher;

    @Override
    public UsuarioAuth login(String login, String password) {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("ERROR: Falta USUARIO . . .");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("ERROR: Falta CLAVE . . .");
        }

        String safeLogin = login.trim();
        String safePassword = password.trim();

        UsuarioAuth usuario = usuarioAuthRepository.findByLogin(safeLogin).orElse(null);
        if (usuario == null) {
            log.warn("Fallo de login (usuario inexistente): {}", safeLogin);
            throw new IllegalArgumentException("ERROR: Usuario NO Válido");
        }

        String dbPassword = usuario.getPassword() != null ? usuario.getPassword().trim() : "";
        if (!passwordHasher.matches(safePassword, dbPassword)) {
            log.warn("Fallo de login (clave incorrecta) para usuario: {}", safeLogin);
            throw new IllegalArgumentException("ERROR: Usuario NO Válido");
        }

        if (!usuario.isActivo()) {
            log.warn("Fallo de login (usuario inactivo): {}", safeLogin);
            throw new IllegalArgumentException("ERROR: Usuario NO Válido");
        }

        // Migración transparente de hashes históricos SHA-256 a Argon2id.
        if (passwordHasher.needsRehash(dbPassword)) {
            String upgraded = passwordHasher.encode(safePassword);
            usuarioAuthRepository.updateCredentials(usuario.getUserId(), upgraded, null);
            usuario.setPassword(upgraded);
            log.info("Hash de contraseña actualizado (rehash) para usuario: {}", safeLogin);
        }

        log.info("Login exitoso para usuario: {}", safeLogin);
        OffsetDateTime newLastLog = OffsetDateTime.now();
        usuario.setLastLog(newLastLog);
        usuarioAuthRepository.updateLastLog(usuario.getUserId(), newLastLog);
        return usuario;
    }
}
