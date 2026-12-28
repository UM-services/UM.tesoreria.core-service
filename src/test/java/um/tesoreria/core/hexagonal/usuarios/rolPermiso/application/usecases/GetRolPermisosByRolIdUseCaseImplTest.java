package um.tesoreria.core.hexagonal.usuarios.rolPermiso.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.PermisoResumen;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.RolPermiso;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.RolResumen;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.out.RolPermisoCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.ports.out.RolPermisoRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetRolPermisosByRolIdUseCaseImplTest {

    @Mock private RolPermisoRepository repository;
    @Mock private RolPermisoCatalogoGateway catalogoGateway;

    @InjectMocks
    private GetRolPermisosByRolIdUseCaseImpl useCase;

    @Test
    void enriqueceEnBloqueConElCatalogo() {
        when(repository.findAllByRolId(2L)).thenReturn(List.of(
                RolPermiso.builder().rolPermisoId(1L).rolId(2L).permisoId(3L).build(),
                RolPermiso.builder().rolPermisoId(2L).rolId(2L).permisoId(4L).build()));
        when(catalogoGateway.findRol(2L)).thenReturn(Optional.of(RolResumen.builder().rolId(2L).nombre("OPERADOR").build()));
        when(catalogoGateway.findAllPermisos()).thenReturn(List.of(
                PermisoResumen.builder().permisoId(3L).clave("chequeras.imprimir").build(),
                PermisoResumen.builder().permisoId(4L).clave("chequeras.eliminar").build()));

        var result = useCase.getByRolId(2L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getRol().getNombre()).isEqualTo("OPERADOR");
        assertThat(result.get(0).getPermiso().getClave()).isEqualTo("chequeras.imprimir");
        assertThat(result.get(1).getPermiso().getClave()).isEqualTo("chequeras.eliminar");
        verify(catalogoGateway, times(1)).findRol(2L);
        verify(catalogoGateway, times(1)).findAllPermisos();
    }

    @Test
    void sinAsignacionesNoConsultaCatalogo() {
        when(repository.findAllByRolId(99L)).thenReturn(List.of());

        assertThat(useCase.getByRolId(99L)).isEmpty();
        verifyNoInteractions(catalogoGateway);
    }
}
