package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.application.exception.UsuarioChequeraFacultadException;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.FacultadResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioChequeraFacultad;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.out.UsuarioChequeraFacultadCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.out.UsuarioChequeraFacultadRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateUsuarioChequeraFacultadUseCaseImplTest {

    @Mock private UsuarioChequeraFacultadRepository repository;
    @Mock private UsuarioChequeraFacultadCatalogoGateway catalogoGateway;

    @InjectMocks
    private CreateUsuarioChequeraFacultadUseCaseImpl useCase;

    @Test
    void creaYEnriqueceLasReferencias() {
        when(catalogoGateway.findUsuario(1L)).thenReturn(Optional.of(UsuarioResumen.builder().userId(1L).build()));
        when(catalogoGateway.findFacultad(2)).thenReturn(Optional.of(FacultadResumen.builder().facultadId(2).build()));
        when(repository.findByUserIdAndFacultadId(1L, 2)).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = useCase.createUsuarioChequeraFacultad(UsuarioChequeraFacultad.builder().userId(1L).facultadId(2).build());

        assertThat(result.getUsuario().getUserId()).isEqualTo(1L);
        assertThat(result.getFacultad().getFacultadId()).isEqualTo(2);
        verify(repository).save(any());
    }

    @Test
    void usuarioInexistenteLanzaExcepcion() {
        when(catalogoGateway.findUsuario(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.createUsuarioChequeraFacultad(
                UsuarioChequeraFacultad.builder().userId(1L).facultadId(2).build()))
                .isInstanceOf(UsuarioChequeraFacultadException.class);
        verify(repository, never()).save(any());
    }
}
