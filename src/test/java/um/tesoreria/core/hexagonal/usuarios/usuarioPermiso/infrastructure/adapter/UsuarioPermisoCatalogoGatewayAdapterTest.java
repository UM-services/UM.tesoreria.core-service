package um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.permiso.domain.model.Permiso;
import um.tesoreria.core.hexagonal.usuarios.permiso.domain.ports.in.GetAllPermisosUseCase;
import um.tesoreria.core.hexagonal.usuarios.permiso.domain.ports.in.GetPermisoByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioPermisoCatalogoGatewayAdapterTest {

    @Mock private GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    @Mock private GetPermisoByIdUseCase getPermisoByIdUseCase;
    @Mock private GetAllPermisosUseCase getAllPermisosUseCase;

    @InjectMocks
    private UsuarioPermisoCatalogoGatewayAdapter adapter;

    @Test
    void mapsUsuarioYPermisos() {
        when(getUsuarioByIdUseCase.getUsuarioById(5L)).thenReturn(Optional.of(Usuario.builder().userId(5L).build()));
        when(getPermisoByIdUseCase.getPermisoById(3L)).thenReturn(Optional.of(Permiso.builder()
                .permisoId(3L).clave("chequeras.imprimir").build()));
        when(getAllPermisosUseCase.getAllPermisos()).thenReturn(List.of(Permiso.builder()
                .permisoId(3L).clave("chequeras.imprimir").build()));

        assertThat(adapter.existsUsuario(5L)).isTrue();
        assertThat(adapter.findPermiso(3L).orElseThrow().getClave()).isEqualTo("chequeras.imprimir");
        assertThat(adapter.findAllPermisos()).extracting("clave").containsExactly("chequeras.imprimir");
    }
}
