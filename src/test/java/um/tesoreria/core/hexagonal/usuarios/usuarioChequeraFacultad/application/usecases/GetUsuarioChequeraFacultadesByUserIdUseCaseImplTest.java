package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.FacultadResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioChequeraFacultad;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.out.UsuarioChequeraFacultadCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.out.UsuarioChequeraFacultadRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetUsuarioChequeraFacultadesByUserIdUseCaseImplTest {

    @Mock private UsuarioChequeraFacultadRepository repository;
    @Mock private UsuarioChequeraFacultadCatalogoGateway catalogoGateway;

    @InjectMocks
    private GetUsuarioChequeraFacultadesByUserIdUseCaseImpl useCase;

    @Test
    void enriqueceUsuarioYFacultadesEnBloque() {
        when(repository.findAllByUserId(1L)).thenReturn(List.of(
                UsuarioChequeraFacultad.builder().usuarioChequeraFacultadId(1L).userId(1L).facultadId(2).build()));
        when(catalogoGateway.findUsuario(1L)).thenReturn(Optional.of(UsuarioResumen.builder().userId(1L).login("ana").build()));
        when(catalogoGateway.findAllFacultades()).thenReturn(List.of(
                FacultadResumen.builder().facultadId(2).nombre("Ingeniería").build()));

        var result = useCase.getByUserId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsuario().getLogin()).isEqualTo("ana");
        assertThat(result.get(0).getFacultad().getNombre()).isEqualTo("Ingeniería");
        verify(catalogoGateway, times(1)).findAllFacultades();
    }

    @Test
    void sinAsignacionesNoConsultaCatalogo() {
        when(repository.findAllByUserId(99L)).thenReturn(List.of());

        assertThat(useCase.getByUserId(99L)).isEmpty();
        verifyNoInteractions(catalogoGateway);
    }
}
