package um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.application.exception.UsuarioPermisoException;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.model.PermisoResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.model.UsuarioPermiso;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.ports.out.UsuarioPermisoCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.ports.out.UsuarioPermisoRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SetUsuarioPermisoUseCaseImplTest {

    @Mock
    private UsuarioPermisoRepository repository;
    @Mock
    private UsuarioPermisoCatalogoGateway catalogoGateway;

    @InjectMocks
    private SetUsuarioPermisoUseCaseImpl useCase;

    @Test
    void set_whenNoOverride_createsIt() {
        when(catalogoGateway.existsUsuario(1L)).thenReturn(true);
        when(catalogoGateway.findPermiso(10L)).thenReturn(Optional.of(PermisoResumen.builder().permisoId(10L).build()));
        when(repository.findByUserIdAndPermisoId(1L, 10L)).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = useCase.setUsuarioPermiso(1L, 10L, (byte) 1);

        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getPermisoId()).isEqualTo(10L);
        assertThat(result.getOtorgado()).isEqualTo((byte) 1);
        assertThat(result.getPermiso().getPermisoId()).isEqualTo(10L);
    }

    @Test
    void set_whenOverrideExists_updatesFlag() {
        var existing = UsuarioPermiso.builder().usuarioPermisoId(7L).userId(1L).permisoId(10L).otorgado((byte) 1).build();
        when(catalogoGateway.existsUsuario(1L)).thenReturn(true);
        when(catalogoGateway.findPermiso(10L)).thenReturn(Optional.of(PermisoResumen.builder().permisoId(10L).build()));
        when(repository.findByUserIdAndPermisoId(1L, 10L)).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = useCase.setUsuarioPermiso(1L, 10L, (byte) 0);

        assertThat(result.getUsuarioPermisoId()).isEqualTo(7L);
        assertThat(result.getOtorgado()).isEqualTo((byte) 0);
    }

    @Test
    void set_whenOtorgadoInvalid_throws() {
        assertThatThrownBy(() -> useCase.setUsuarioPermiso(1L, 10L, (byte) 2))
                .isInstanceOf(UsuarioPermisoException.class);
        verifyNoInteractions(repository, catalogoGateway);
    }
}
