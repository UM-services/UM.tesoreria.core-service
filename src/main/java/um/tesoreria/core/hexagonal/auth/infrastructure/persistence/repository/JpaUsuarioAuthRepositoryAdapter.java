package um.tesoreria.core.hexagonal.auth.infrastructure.persistence.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuth;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuthDatos;
import um.tesoreria.core.hexagonal.auth.domain.ports.out.UsuarioAuthRepository;
import um.tesoreria.core.hexagonal.auth.infrastructure.persistence.mapper.UsuarioAuthMapper;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.UsuarioAuthUseCase;

import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaUsuarioAuthRepositoryAdapter implements UsuarioAuthRepository {

    private final UsuarioAuthUseCase usuarioAuthUseCase;
    private final UsuarioAuthMapper usuarioAuthMapper;

    @Override
    public Optional<UsuarioAuth> findById(Long userId) {
        return usuarioAuthUseCase.findById(userId).map(usuario -> usuarioAuthMapper.toDomainModel(
                new UsuarioAuthDatos(usuario.getUserId(), usuario.getLogin(), usuario.getPassword(),
                        usuario.getNombre(), usuario.getDependenciaId(), usuario.getGeograficaId(),
                        usuario.getImprimeChequera(), usuario.getNumeroOpManual(),
                        usuario.getHabilitaOpEliminacion(), usuario.getEliminaChequera(),
                        usuario.getModificaChequera(), usuario.getLastLog(), usuario.getGoogleMail(),
                        usuario.getActivo(), usuario.getAdministrador(), usuario.getUsuarioExterno(),
                        usuario.getDebeCambiarClave())));
    }

    @Override
    public Optional<UsuarioAuth> findByLogin(String login) {
        return usuarioAuthUseCase.findByLogin(login).map(usuario -> usuarioAuthMapper.toDomainModel(
                new UsuarioAuthDatos(usuario.getUserId(), usuario.getLogin(), usuario.getPassword(),
                        usuario.getNombre(), usuario.getDependenciaId(), usuario.getGeograficaId(),
                        usuario.getImprimeChequera(), usuario.getNumeroOpManual(),
                        usuario.getHabilitaOpEliminacion(), usuario.getEliminaChequera(),
                        usuario.getModificaChequera(), usuario.getLastLog(), usuario.getGoogleMail(),
                        usuario.getActivo(), usuario.getAdministrador(), usuario.getUsuarioExterno(),
                        usuario.getDebeCambiarClave())));
    }

    @Override
    public Optional<UsuarioAuth> findByPassword(String password) {
        return usuarioAuthUseCase.findByPassword(password).map(usuario -> usuarioAuthMapper.toDomainModel(
                new UsuarioAuthDatos(usuario.getUserId(), usuario.getLogin(), usuario.getPassword(),
                        usuario.getNombre(), usuario.getDependenciaId(), usuario.getGeograficaId(),
                        usuario.getImprimeChequera(), usuario.getNumeroOpManual(),
                        usuario.getHabilitaOpEliminacion(), usuario.getEliminaChequera(),
                        usuario.getModificaChequera(), usuario.getLastLog(), usuario.getGoogleMail(),
                        usuario.getActivo(), usuario.getAdministrador(), usuario.getUsuarioExterno(),
                        usuario.getDebeCambiarClave())));
    }

    @Override
    @Transactional
    public void updateLastLog(Long userId, OffsetDateTime lastLog) {
        usuarioAuthUseCase.updateLastLog(userId, lastLog);
    }

    @Override
    @Transactional
    public void updateCredentials(Long userId, String password, String nombre) {
        usuarioAuthUseCase.updateCredentials(userId, password, nombre);
    }
}
