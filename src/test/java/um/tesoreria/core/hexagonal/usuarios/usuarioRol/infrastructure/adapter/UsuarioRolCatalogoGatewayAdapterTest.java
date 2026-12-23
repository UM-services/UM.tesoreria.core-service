package um.tesoreria.core.hexagonal.usuarios.usuarioRol.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.model.Rol;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.in.GetAllRolesUseCase;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.in.GetRolByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioRolCatalogoGatewayAdapterTest {

    @Mock private GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    @Mock private GetRolByIdUseCase getRolByIdUseCase;
    @Mock private GetAllRolesUseCase getAllRolesUseCase;

    @InjectMocks
    private UsuarioRolCatalogoGatewayAdapter adapter;

    @Test
    void mapsUsuarioYRoles() {
        when(getUsuarioByIdUseCase.getUsuarioById(5L)).thenReturn(Optional.of(Usuario.builder().userId(5L).build()));
        when(getRolByIdUseCase.getRolById(2L)).thenReturn(Optional.of(Rol.builder().rolId(2L).nombre("OPERADOR").build()));
        when(getAllRolesUseCase.getAllRoles()).thenReturn(List.of(Rol.builder().rolId(2L).nombre("OPERADOR").build()));

        assertThat(adapter.existsUsuario(5L)).isTrue();
        assertThat(adapter.findRol(2L).orElseThrow().getNombre()).isEqualTo("OPERADOR");
        assertThat(adapter.findAllRoles()).extracting("nombre").containsExactly("OPERADOR");
    }
}
