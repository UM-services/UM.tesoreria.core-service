package um.tesoreria.core.hexagonal.auth.application.usecases;

import org.apache.commons.codec.digest.DigestUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuth;
import um.tesoreria.core.hexagonal.auth.domain.ports.out.UsuarioAuthRepository;
import um.tesoreria.core.security.PasswordHasher;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseImplTest {

    @Mock
    private UsuarioAuthRepository repository;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private LoginUseCaseImpl useCase;

    @Test
    void loginConArgon2idValidoActualizaLastLog() {
        UsuarioAuth usuario = usuario("$argon2id$v=19$m=65536,t=3,p=1$salt$hash");
        when(repository.findByLogin("daniel")).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("clave", "$argon2id$v=19$m=65536,t=3,p=1$salt$hash")).thenReturn(true);
        when(passwordHasher.needsRehash("$argon2id$v=19$m=65536,t=3,p=1$salt$hash")).thenReturn(false);

        UsuarioAuth result = useCase.login("daniel", "clave");

        assertThat(result).isSameAs(usuario);
        verify(repository).updateLastLog(eq(1L), any());
    }

    @Test
    void loginConSha256ValidoRehasheaAFormatoNuevo() {
        String legacy = DigestUtils.sha256Hex("claveVieja");
        UsuarioAuth usuario = usuario(legacy);
        when(repository.findByLogin("daniel")).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("claveVieja", legacy)).thenReturn(true);
        when(passwordHasher.needsRehash(legacy)).thenReturn(true);
        when(passwordHasher.encode("claveVieja")).thenReturn("$argon2id$v=19$m=65536,t=3,p=1$salt$nuevo");

        UsuarioAuth result = useCase.login("daniel", "claveVieja");

        assertThat(result.getPassword()).isEqualTo("$argon2id$v=19$m=65536,t=3,p=1$salt$nuevo");
        verify(repository).updateCredentials(1L, "$argon2id$v=19$m=65536,t=3,p=1$salt$nuevo", null);
        verify(repository).updateLastLog(eq(1L), any());
    }

    @Test
    void loginDeUsuarioInexistenteNoBuscaPorPassword() {
        when(repository.findByLogin("fantasma")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.login("fantasma", "clave"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ERROR: Usuario NO Válido");
    }

    @Test
    void loginClaveIncorrectaFalla() {
        UsuarioAuth usuario = usuario("$argon2id$v=19$m=65536,t=3,p=1$salt$hash");
        when(repository.findByLogin("daniel")).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("mala", "$argon2id$v=19$m=65536,t=3,p=1$salt$hash")).thenReturn(false);

        assertThatThrownBy(() -> useCase.login("daniel", "mala"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ERROR: Usuario NO Válido");
    }

    @Test
    void loginUsuarioInactivoFalla() {
        UsuarioAuth usuario = usuario("$argon2id$v=19$m=65536,t=3,p=1$salt$hash");
        usuario.setActivo((byte) 0);
        when(repository.findByLogin("daniel")).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("clave", "$argon2id$v=19$m=65536,t=3,p=1$salt$hash")).thenReturn(true);

        assertThatThrownBy(() -> useCase.login("daniel", "clave"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ERROR: Usuario NO Válido");
        verify(repository, never()).updateLastLog(any(), any());
    }

    @Test
    void loginRechazaCamposVacios() {
        assertThatThrownBy(() -> useCase.login(" ", "clave"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ERROR: Falta USUARIO . . .");
        assertThatThrownBy(() -> useCase.login("daniel", " "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ERROR: Falta CLAVE . . .");
    }

    private UsuarioAuth usuario(String hash) {
        UsuarioAuth usuario = new UsuarioAuth();
        usuario.setUserId(1L);
        usuario.setLogin("daniel");
        usuario.setPassword(hash);
        usuario.setActivo((byte) 1);
        return usuario;
    }
}
