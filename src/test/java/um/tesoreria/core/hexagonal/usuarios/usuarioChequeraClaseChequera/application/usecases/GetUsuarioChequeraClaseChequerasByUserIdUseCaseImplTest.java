package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.ClaseChequeraResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.UsuarioChequeraClaseChequera;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.ports.out.UsuarioChequeraClaseChequeraCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.ports.out.UsuarioChequeraClaseChequeraRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetUsuarioChequeraClaseChequerasByUserIdUseCaseImplTest {

    @Mock private UsuarioChequeraClaseChequeraRepository repository;
    @Mock private UsuarioChequeraClaseChequeraCatalogoGateway catalogoGateway;

    @InjectMocks
    private GetUsuarioChequeraClaseChequerasByUserIdUseCaseImpl useCase;

    @Test
    void getByUserId_enriqueceClasesEnBloque() {
        when(repository.findAllByUserId(1L)).thenReturn(List.of(
                UsuarioChequeraClaseChequera.builder().usuarioChequeraClaseChequeraId(1L).userId(1L).claseChequeraId(20).build()));
        when(catalogoGateway.findAllClasesChequera()).thenReturn(List.of(
                ClaseChequeraResumen.builder().claseChequeraId(20).nombre("Planilla").build()));

        var actual = useCase.getByUserId(1L);

        assertThat(actual).hasSize(1);
        assertThat(actual.get(0).getClaseChequera().getNombre()).isEqualTo("Planilla");
        verify(catalogoGateway, times(1)).findAllClasesChequera();
    }

    @Test
    void getByUserId_whenEmpty_noConsultaCatalogo() {
        when(repository.findAllByUserId(99L)).thenReturn(List.of());

        assertThat(useCase.getByUserId(99L)).isEmpty();
        verifyNoInteractions(catalogoGateway);
    }
}
