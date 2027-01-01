package um.tesoreria.core.hexagonal.usuarios.rol.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.usuarios.rol.application.exception.RolManifestException;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.model.PermisoCatalogo;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.model.Rol;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.model.RolSemilla;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.model.SyncRolesResultado;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.out.CatalogoPermisosGateway;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.out.RolPermisoSyncGateway;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.out.RolRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SyncRolesUseCaseImplTest {

    private RolRepository rolRepository;
    private RolPermisoSyncGateway rolPermisoGateway;
    private CatalogoPermisosGateway catalogoPermisosGateway;
    private SyncRolesUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        rolRepository = mock(RolRepository.class);
        rolPermisoGateway = mock(RolPermisoSyncGateway.class);
        catalogoPermisosGateway = mock(CatalogoPermisosGateway.class);
        useCase = new SyncRolesUseCaseImpl(rolRepository, rolPermisoGateway, catalogoPermisosGateway);

        when(catalogoPermisosGateway.findAll()).thenReturn(List.of(
                permiso(1L, "chequeras.eliminar"),
                permiso(2L, "chequeras.imprimir"),
                permiso(3L, "compras.gastos")));
        when(rolRepository.save(any())).thenAnswer(invocation -> {
            Rol rol = invocation.getArgument(0);
            if (rol.getRolId() == null) {
                rol.setRolId(10L);
            }
            return rol;
        });
        when(rolPermisoGateway.findPermisoIdsByRolId(anyLong())).thenReturn(List.of());
    }

    private PermisoCatalogo permiso(Long id, String clave) {
        return PermisoCatalogo.builder()
                .permisoId(id)
                .aplicacion("TESORERIA")
                .clave(clave)
                .build();
    }

    private RolSemilla semilla(String nombre, String... permisos) {
        return RolSemilla.builder()
                .nombre(nombre)
                .descripcion("Rol " + nombre)
                .aplicacion("TESORERIA")
                .activo((byte) 1)
                .permisos(List.of(permisos))
                .build();
    }

    @Test
    void rolNuevoSeCreaConSusPermisos() {
        SyncRolesResultado resultado = useCase.sync(
                List.of(semilla("OPERADOR_CHEQUERAS", "chequeras.*")), false);

        assertThat(resultado.getRolesAgregados()).isEqualTo(1);
        assertThat(resultado.getRolesCreados()).containsExactly("TESORERIA::OPERADOR_CHEQUERAS");
        assertThat(resultado.getPermisosAgregados()).isEqualTo(2);
        verify(rolRepository).save(any(Rol.class));
        verify(rolPermisoGateway, times(2)).add(anyLong(), anyLong());
        verify(rolPermisoGateway, never()).remove(anyLong(), anyLong());
    }

    @Test
    void comodinTotalAsignaTodoElCatalogo() {
        SyncRolesResultado resultado = useCase.sync(
                List.of(semilla("ADMIN_TESORERIA", "*")), false);

        assertThat(resultado.getPermisosAgregados()).isEqualTo(3);
        verify(rolPermisoGateway, times(3)).add(anyLong(), anyLong());
    }

    @Test
    void rolExistenteReconciliaLaMatriz() {
        Rol existente = Rol.builder()
                .rolId(10L)
                .nombre("OPERADOR_CHEQUERAS")
                .descripcion("Descripción vieja")
                .aplicacion("TESORERIA")
                .activo((byte) 1)
                .build();
        when(rolRepository.findByAplicacionAndNombre("TESORERIA", "OPERADOR_CHEQUERAS"))
                .thenReturn(Optional.of(existente));
        // Tiene compras.gastos (3), que no está declarado: debe quitarse.
        when(rolPermisoGateway.findPermisoIdsByRolId(10L))
                .thenReturn(List.of(3L));

        SyncRolesResultado resultado = useCase.sync(
                List.of(semilla("OPERADOR_CHEQUERAS", "chequeras.*")), false);

        assertThat(resultado.getRolesAgregados()).isZero();
        assertThat(resultado.getRolesActualizados()).isEqualTo(1);
        assertThat(resultado.getPermisosAgregados()).isEqualTo(2);
        assertThat(resultado.getPermisosQuitados()).isEqualTo(1);
        verify(rolRepository).save(existente);
        verify(rolPermisoGateway).remove(10L, 3L);
    }

    @Test
    void permisoInexistenteCortaElSync() {
        assertThatThrownBy(() -> useCase.sync(
                List.of(semilla("OPERADOR_CHEQUERAS", "chequeras.no_existe")), false))
                .isInstanceOf(RolManifestException.class)
                .hasMessageContaining("chequeras.no_existe");

        verify(rolRepository, never()).save(any(Rol.class));
    }

    @Test
    void comodinSinCoincidenciasSoloAvisa() {
        SyncRolesResultado resultado = useCase.sync(
                List.of(semilla("CONSULTA_EXTERNO", "externo.*")), false);

        assertThat(resultado.getRolesAgregados()).isEqualTo(1);
        assertThat(resultado.getPermisosAgregados()).isZero();
        verify(rolPermisoGateway, never()).add(anyLong(), anyLong());
    }

    @Test
    void dryRunNoEscribe() {
        SyncRolesResultado resultado = useCase.sync(
                List.of(semilla("OPERADOR_CHEQUERAS", "chequeras.*")), true);

        assertThat(resultado.isDryRun()).isTrue();
        assertThat(resultado.getRolesAgregados()).isEqualTo(1);
        assertThat(resultado.getPermisosAgregados()).isEqualTo(2);
        verify(rolRepository, never()).save(any(Rol.class));
        verify(rolPermisoGateway, never()).add(anyLong(), anyLong());
    }

    @Test
    void manifiestoVacioFalla() {
        assertThatThrownBy(() -> useCase.sync(List.of(), false))
                .isInstanceOf(RolManifestException.class)
                .hasMessageContaining("vacío");
    }

    @Test
    void claveExactaSeResuelveSinComodin() {
        SyncRolesResultado resultado = useCase.sync(
                List.of(semilla("OPERADOR_CHEQUERAS", "chequeras.eliminar")), false);

        assertThat(resultado.getPermisosAgregados()).isEqualTo(1);
        verify(rolPermisoGateway).add(anyLong(), anyLong());
    }
}
