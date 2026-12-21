package um.tesoreria.core.hexagonal.personas.postal.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import um.tesoreria.core.hexagonal.personas.postal.application.exception.PostalException;
import um.tesoreria.core.hexagonal.personas.postal.domain.model.Postal;
import um.tesoreria.core.hexagonal.personas.postal.domain.ports.out.PostalRepository;

class PostalServiceTest {

    private PostalRepository repository;
    private PostalService service;

    @BeforeEach
    void setUp() {
        repository = mock(PostalRepository.class);
        service = new PostalService(repository);
    }

    @Test
    void devuelveElPostalYSiNoExisteLanzaExcepcionLegacy() {
        when(repository.findByCodigopostal(5500)).thenReturn(Optional.of(
                Postal.builder().codigopostal(5500).localidad("Mendoza").build()));
        when(repository.findByCodigopostal(9999)).thenReturn(Optional.empty());

        assertThat(service.findByCodigopostal(5500).getLocalidad()).isEqualTo("Mendoza");
        assertThatThrownBy(() -> service.findByCodigopostal(9999))
                .isInstanceOfSatisfying(PostalException.class,
                        e -> assertThat(e.getMessage()).isEqualTo("Cannot find Postal 9999"));
    }

}
