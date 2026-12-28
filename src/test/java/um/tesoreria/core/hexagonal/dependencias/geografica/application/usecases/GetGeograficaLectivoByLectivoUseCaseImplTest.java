package um.tesoreria.core.hexagonal.dependencias.geografica.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.GeograficaLectivo;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.out.GeograficaLectivoRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetGeograficaLectivoByLectivoUseCaseImplTest {

    @Test
    void delegaEnElRepositorioDeLaVista() {
        GeograficaLectivoRepository repository = mock(GeograficaLectivoRepository.class);
        GeograficaLectivo expected = GeograficaLectivo.builder()
                .unified("1").geograficaId(1).nombre("Centro").lectivoId(2).build();
        when(repository.findAllByLectivoId(2)).thenReturn(List.of(expected));

        var result = new GetGeograficaLectivoByLectivoUseCaseImpl(repository).getByLectivoId(2);

        assertThat(result).containsExactly(expected);
    }
}
