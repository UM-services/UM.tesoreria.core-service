package um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.model.PermisoResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.model.UsuarioPermiso;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.ports.out.UsuarioPermisoCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.ports.out.UsuarioPermisoRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetUsuarioPermisosByUserIdUseCaseImplTest {

    @Mock private UsuarioPermisoRepository repository;
    @Mock private UsuarioPermisoCatalogoGateway catalogoGateway;

    @InjectMocks
    private GetUsuarioPermisosByUserIdUseCaseImpl useCase;

    @Test
    void enriquecePermisosEnBloque() {
        when(repository.findAllByUserId(5L)).thenReturn(List.of(
                UsuarioPermiso.builder().usuarioPermisoId(1L).userId(5L).permisoId(10L).otorgado((byte) 1).build()));
        when(catalogoGateway.findAllPermisos()).thenReturn(List.of(
                PermisoResumen.builder().permisoId(10L).clave("pagos.aprobar").build()));

        var result = useCase.getByUserId(5L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPermiso().getClave()).isEqualTo("pagos.aprobar");
        verify(catalogoGateway, times(1)).findAllPermisos();
    }

    @Test
    void sinOverridesNoConsultaCatalogo() {
        when(repository.findAllByUserId(99L)).thenReturn(List.of());

        assertThat(useCase.getByUserId(99L)).isEmpty();
        verifyNoInteractions(catalogoGateway);
    }
}
