package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.GeograficaResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.UsuarioChequeraGeografica;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.ports.out.UsuarioChequeraGeograficaCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.ports.out.UsuarioChequeraGeograficaRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetUsuarioChequeraGeograficasByUserIdUseCaseImplTest {

    @Mock private UsuarioChequeraGeograficaRepository repository;
    @Mock private UsuarioChequeraGeograficaCatalogoGateway catalogoGateway;

    @InjectMocks
    private GetUsuarioChequeraGeograficasByUserIdUseCaseImpl useCase;

    @Test
    void getByUserId_enriqueceGeograficasEnBloque() {
        when(repository.findAllByUserId(1L)).thenReturn(List.of(
                UsuarioChequeraGeografica.builder().usuarioChequeraGeograficaId(1L).userId(1L).geograficaId(20).build()));
        when(catalogoGateway.findAllGeograficas()).thenReturn(List.of(
                GeograficaResumen.builder().geograficaId(20).nombre("Sede Norte").build()));

        var actual = useCase.getByUserId(1L);

        assertThat(actual).hasSize(1);
        assertThat(actual.get(0).getGeografica().getNombre()).isEqualTo("Sede Norte");
        verify(catalogoGateway, times(1)).findAllGeograficas();
    }

    @Test
    void getByUserId_whenEmpty_noConsultaCatalogo() {
        when(repository.findAllByUserId(99L)).thenReturn(List.of());

        assertThat(useCase.getByUserId(99L)).isEmpty();
        verifyNoInteractions(catalogoGateway);
    }
}
