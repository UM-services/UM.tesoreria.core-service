package um.tesoreria.core.hexagonal.usuarios.usuarioRol.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model.RolResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model.UsuarioRol;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.ports.out.UsuarioRolCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.ports.out.UsuarioRolRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetUsuarioRolesByUserIdUseCaseImplTest {

    @Mock private UsuarioRolRepository repository;
    @Mock private UsuarioRolCatalogoGateway catalogoGateway;

    @InjectMocks
    private GetUsuarioRolesByUserIdUseCaseImpl useCase;

    @Test
    void enriqueceRolesEnBloque() {
        when(repository.findAllByUserId(5L)).thenReturn(List.of(
                UsuarioRol.builder().usuarioRolId(1L).userId(5L).rolId(2L).build()));
        when(catalogoGateway.findAllRoles()).thenReturn(List.of(
                RolResumen.builder().rolId(2L).nombre("OPERADOR_CHEQUERAS").build()));

        var result = useCase.getByUserId(5L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRol().getNombre()).isEqualTo("OPERADOR_CHEQUERAS");
        verify(catalogoGateway, times(1)).findAllRoles();
    }

    @Test
    void sinAsignacionesNoConsultaCatalogo() {
        when(repository.findAllByUserId(99L)).thenReturn(List.of());

        assertThat(useCase.getByUserId(99L)).isEmpty();
        verifyNoInteractions(catalogoGateway);
    }
}
