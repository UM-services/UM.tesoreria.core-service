package um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.application.exception.PermisoEfectivoException;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoOverride;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoPermiso;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivoUsuario;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.out.PermisoEfectivoGateway;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetPermisosEfectivosUseCaseImplTest {

    @Mock
    private PermisoEfectivoGateway permisoEfectivoGateway;

    @InjectMocks
    private GetPermisosEfectivosUseCaseImpl useCase;

    private PermisoEfectivoPermiso permiso(String clave, byte activo) {
        return PermisoEfectivoPermiso.builder().clave(clave).activo(activo).build();
    }

    @Test
    void mergesRolesOverridesAndLegacyBridge() {
        var usuario = PermisoEfectivoUsuario.builder()
                .userId(1L).imprimeChequera((byte) 1).administrador((byte) 0).build();
        when(permisoEfectivoGateway.findUsuario(1L)).thenReturn(Optional.of(usuario));
        when(permisoEfectivoGateway.findRolIdsByUserId(1L)).thenReturn(List.of(5L));
        when(permisoEfectivoGateway.findPermisosByRolId(5L)).thenReturn(List.of(
                permiso("chequeras.eliminar", (byte) 1),
                permiso("compras.ver", (byte) 0)));
        when(permisoEfectivoGateway.findOverridesByUserId(1L)).thenReturn(List.of(
                // revoca lo heredado del rol
                PermisoEfectivoOverride.builder().otorgado((byte) 0)
                        .permiso(permiso("chequeras.eliminar", (byte) 1)).build(),
                // otorga un permiso puntual
                PermisoEfectivoOverride.builder().otorgado((byte) 1)
                        .permiso(permiso("pagos.aprobar", (byte) 1)).build()));

        var result = useCase.getPermisosEfectivos(1L);

        // rol aporta chequeras.eliminar (revocado por override) y compras.ver (inactivo, excluido);
        // override otorga pagos.aprobar; bridge legacy agrega chequeras.imprimir.
        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getPermisos()).containsExactly("chequeras.imprimir", "pagos.aprobar");
    }

    @Test
    void whenUserIdNull_throws() {
        assertThatThrownBy(() -> useCase.getPermisosEfectivos(null))
                .isInstanceOf(PermisoEfectivoException.class);
        verifyNoInteractions(permisoEfectivoGateway);
    }

    @Test
    void whenUsuarioMissing_throws() {
        when(permisoEfectivoGateway.findUsuario(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getPermisosEfectivos(99L))
                .isInstanceOf(PermisoEfectivoException.class);
    }
}
