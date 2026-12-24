package um.tesoreria.core.hexagonal.usuarios.usuario.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.out.UsuarioRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioAuthUseCaseImplTest {

    @Mock
    private UsuarioRepository repository;

    @InjectMocks
    private UsuarioAuthUseCaseImpl useCase;

    @Test
    void delegaLecturasYSinHashearLaClaveYActualizacionesDirigidas() {
        OffsetDateTime now = OffsetDateTime.parse("2026-12-24T10:00:00Z");
        Usuario usuario = Usuario.builder().userId(1L).login("externo").password("hash").build();
        when(repository.findByUserId(1L)).thenReturn(Optional.of(usuario));
        when(repository.findByLogin("externo")).thenReturn(Optional.of(usuario));
        when(repository.findByPassword("hash")).thenReturn(Optional.of(usuario));

        assertThat(useCase.findById(1L)).contains(usuario);
        assertThat(useCase.findByLogin("externo")).contains(usuario);
        assertThat(useCase.findByPassword("hash")).contains(usuario);

        useCase.updateLastLog(1L, now);
        useCase.updateCredentials(1L, "nuevoHash", "Nombre");

        verify(repository).updateLastLog(1L, now);
        verify(repository).updateCredentials(1L, "nuevoHash", "Nombre");
    }
}
