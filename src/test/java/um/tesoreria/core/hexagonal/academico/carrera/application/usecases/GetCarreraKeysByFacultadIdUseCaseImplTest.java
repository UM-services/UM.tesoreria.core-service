package um.tesoreria.core.hexagonal.academico.carrera.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.CarreraKey;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out.CarreraKeyRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetCarreraKeysByFacultadIdUseCaseImplTest {

    @Test
    void delegaEnElRepositorioDeLaVista() {
        CarreraKeyRepository repository = mock(CarreraKeyRepository.class);
        CarreraKey expected = CarreraKey.builder()
                .unified("1.2.3").facultadId(1).planId(2).carreraId(3).nombre("Carrera").build();
        when(repository.findAllByFacultadId(1)).thenReturn(List.of(expected));

        var result = new GetCarreraKeysByFacultadIdUseCaseImpl(repository).getByFacultadId(1);

        assertThat(result).containsExactly(expected);
    }
}
