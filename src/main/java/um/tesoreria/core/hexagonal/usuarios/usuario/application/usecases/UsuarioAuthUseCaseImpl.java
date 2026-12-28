package um.tesoreria.core.hexagonal.usuarios.usuario.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.UsuarioAuthUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.out.UsuarioRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UsuarioAuthUseCaseImpl implements UsuarioAuthUseCase {

    private final UsuarioRepository repository;

    @Override
    public Optional<Usuario> findById(Long userId) {
        return repository.findByUserId(userId);
    }

    @Override
    public Optional<Usuario> findByLogin(String login) {
        return repository.findByLogin(login);
    }

    @Override
    public Optional<Usuario> findByPassword(String password) {
        return repository.findByPassword(password);
    }

    @Override
    @Transactional
    public void updateLastLog(Long userId, OffsetDateTime lastLog) {
        repository.updateLastLog(userId, lastLog);
    }

    @Override
    @Transactional
    public void updateCredentials(Long userId, String password, String nombre) {
        repository.updateCredentials(userId, password, nombre);
    }

}
