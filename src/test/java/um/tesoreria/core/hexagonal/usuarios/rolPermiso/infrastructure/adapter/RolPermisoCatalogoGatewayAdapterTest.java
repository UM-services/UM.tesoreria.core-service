package um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.permiso.domain.model.Permiso;
import um.tesoreria.core.hexagonal.usuarios.permiso.domain.ports.in.GetAllPermisosUseCase;
import um.tesoreria.core.hexagonal.usuarios.permiso.domain.ports.in.GetPermisoByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.model.Rol;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.in.GetRolByIdUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RolPermisoCatalogoGatewayAdapterTest {

    @Mock private GetRolByIdUseCase getRolByIdUseCase;
    @Mock private GetPermisoByIdUseCase getPermisoByIdUseCase;
    @Mock private GetAllPermisosUseCase getAllPermisosUseCase;

    @InjectMocks
    private RolPermisoCatalogoGatewayAdapter adapter;

    @Test
    void mapsRolYPermisosDelCatalogo() {
        when(getRolByIdUseCase.getRolById(2L)).thenReturn(Optional.of(Rol.builder()
                .rolId(2L).nombre("OPERADOR").descripcion("Operador").aplicacion("TESORERIA").activo((byte) 1).build()));
        when(getPermisoByIdUseCase.getPermisoById(3L)).thenReturn(Optional.of(Permiso.builder()
                .permisoId(3L).clave("chequeras.imprimir").descripcion("Imprimir").modulo("chequeras")
                .aplicacion("TESORERIA").activo((byte) 1).build()));
        when(getAllPermisosUseCase.getAllPermisos()).thenReturn(List.of(Permiso.builder()
                .permisoId(3L).clave("chequeras.imprimir").build()));

        assertThat(adapter.findRol(2L).orElseThrow().getNombre()).isEqualTo("OPERADOR");
        assertThat(adapter.findPermiso(3L).orElseThrow().getClave()).isEqualTo("chequeras.imprimir");
        assertThat(adapter.findAllPermisos()).extracting("clave").containsExactly("chequeras.imprimir");
    }
}
