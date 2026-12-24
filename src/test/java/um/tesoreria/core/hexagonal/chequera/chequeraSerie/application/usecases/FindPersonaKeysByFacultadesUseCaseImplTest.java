package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class FindPersonaKeysByFacultadesUseCaseImplTest {

    private final ChequeraSerieRepository repository = mock(ChequeraSerieRepository.class);
    private final FindPersonaKeysByFacultadesUseCaseImpl useCase = new FindPersonaKeysByFacultadesUseCaseImpl(repository);

    @Test
    void devuelveClavesDelRepositorioCuandoHayFacultades() {
        when(repository.findPersonaKeysByFacultadIdIn(List.of(1, 3))).thenReturn(List.of("100.1", "200.2"));

        assertThat(useCase.findPersonaKeysByFacultades(List.of(1, 3))).containsExactly("100.1", "200.2");
    }

    @Test
    void devuelveVacioSinConsultarCuandoNoHayFacultades() {
        assertThat(useCase.findPersonaKeysByFacultades(List.of())).isEmpty();
        assertThat(useCase.findPersonaKeysByFacultades(null)).isEmpty();
        verifyNoInteractions(repository);
    }

}
