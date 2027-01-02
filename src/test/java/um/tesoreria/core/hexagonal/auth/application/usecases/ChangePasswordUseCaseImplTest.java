package um.tesoreria.core.hexagonal.auth.application.usecases;

import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChangePasswordUseCaseImplTest {

    @Mock
    private UsuarioAuthRepository usuarioAuthRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private ChangePasswordUseCaseImpl useCase;

    private UsuarioAuth usuario;

    @BeforeEach
    void setUp() {
        usuario = new UsuarioAuth();
        usuario.setUserId(10L);
        usuario.setLogin("operador1");
        usuario.setPassword("argon2id-actual");
        usuario.setNombre("Operador Uno");
        usuario.setActivo((byte) 1);
        usuario.setDebeCambiarClave((byte) 1);
    }

    @Test
    void changePassword_whenNewPasswordIsEmpty_throwsException() {
        assertThatThrownBy(() -> useCase.changePassword(10L, "operador1", "claveVieja123", "", "", "Operador Uno"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ERROR: Falta CLAVE . . .");
        verifyNoInteractions(usuarioAuthRepository, passwordHasher);
    }

    @Test
    void changePassword_whenPasswordsDoNotMatch_throwsException() {
        assertThatThrownBy(() -> useCase.changePassword(10L, "operador1", "claveVieja123", "nuevaClave1", "otraClave2", "Operador"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ERROR: Claves NO Coinciden");
    }

    @Test
    void changePassword_whenUserNotFound_throwsException() {
        when(usuarioAuthRepository.findById(99L)).thenReturn(Optional.empty());
        when(usuarioAuthRepository.findByLogin("inexistente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.changePassword(99L, "inexistente", "claveVieja123", "nueva123", "nueva123", "Nombre"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ERROR: Usuario NO Encontrado");
    }

    @Test
    void changePassword_whenCurrentPasswordIncorrect_throwsException() {
        when(usuarioAuthRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("claveIncorrecta", "argon2id-actual")).thenReturn(false);

        assertThatThrownBy(() -> useCase.changePassword(10L, "operador1", "claveIncorrecta", "nueva123", "nueva123", "Operador"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("ERROR: Usuario NO Autenticado");
    }

    @Test
    void changePassword_successfulUpdate() {
        when(usuarioAuthRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("claveVieja123", "argon2id-actual")).thenReturn(true);
        when(passwordHasher.encode("nuevaClaveSegura123")).thenReturn("argon2id-nuevo");

        UsuarioAuth result = useCase.changePassword(10L, "operador1", "claveVieja123", "nuevaClaveSegura123", "nuevaClaveSegura123", "Operador Renombrado");

        assertThat(result).isNotNull();
        assertThat(result.getPassword()).isEqualTo("argon2id-nuevo");
        assertThat(result.getNombre()).isEqualTo("Operador Renombrado");
        assertThat(result.getDebeCambiarClave()).isEqualTo((byte) 0);
        verify(usuarioAuthRepository).updateCredentials(10L, "argon2id-nuevo", "Operador Renombrado");
    }

    @Test
    void changePassword_withoutNombre_passesNullNombre() {
        when(usuarioAuthRepository.findById(10L)).thenReturn(Optional.of(usuario));
        when(passwordHasher.matches("claveVieja123", "argon2id-actual")).thenReturn(true);
        when(passwordHasher.encode("nuevaClaveSegura123")).thenReturn("argon2id-nuevo");

        UsuarioAuth result = useCase.changePassword(10L, "operador1", "claveVieja123", "nuevaClaveSegura123", "nuevaClaveSegura123", "  ");

        assertThat(result.getNombre()).isEqualTo("Operador Uno");
        verify(usuarioAuthRepository).updateCredentials(10L, "argon2id-nuevo", null);
    }
}
