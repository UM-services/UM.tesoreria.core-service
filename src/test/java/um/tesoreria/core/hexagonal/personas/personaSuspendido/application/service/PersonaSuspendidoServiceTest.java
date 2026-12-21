package um.tesoreria.core.hexagonal.personas.personaSuspendido.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import um.tesoreria.core.hexagonal.personas.personaSuspendido.application.exception.PersonaSuspendidoException;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.model.PersonaSuspendido;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.ports.out.PersonaSuspendidoRepository;

class PersonaSuspendidoServiceTest {

    private PersonaSuspendidoRepository repository;
    private PersonaSuspendidoService service;

    @BeforeEach
    void setUp() {
        repository = mock(PersonaSuspendidoRepository.class);
        service = new PersonaSuspendidoService(repository);
    }

    @Test
    void findAllBySedeYBusquedasConservanElModelo() {
        PersonaSuspendido suspendido = new PersonaSuspendido(7L, new BigDecimal("10"), 2, 1, 3, (byte) 0);
        when(repository.findAllByFacultadIdAndGeograficaId(1, 3)).thenReturn(List.of(suspendido));
        when(repository.findByPersonaSuspendidoId(7L)).thenReturn(Optional.of(suspendido));
        when(repository.findByPersonaIdAndDocumentoId(new BigDecimal("10"), 2)).thenReturn(Optional.of(suspendido));

        assertThat(service.findAllBySede(1, 3)).containsExactly(suspendido);
        assertThat(service.findByPersonaSuspendidoId(7L).personaKey()).isEqualTo("10.2");
        assertThat(service.findByUnique(new BigDecimal("10"), 2).getFacultadId()).isEqualTo(1);
    }

    @Test
    void busquedasInexistentesLanzanExcepcionesLegacy() {
        when(repository.findByPersonaSuspendidoId(7L)).thenReturn(Optional.empty());
        when(repository.findByPersonaIdAndDocumentoId(new BigDecimal("10"), 2)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByPersonaSuspendidoId(7L))
                .isInstanceOfSatisfying(PersonaSuspendidoException.class,
                        e -> assertThat(e.getMessage()).isEqualTo("Cannot find PersonaSuspendido: 7"));
        assertThatThrownBy(() -> service.findByUnique(new BigDecimal("10"), 2))
                .isInstanceOfSatisfying(PersonaSuspendidoException.class,
                        e -> assertThat(e.getMessage()).isEqualTo("Cannot find PersonaSuspendido: 10/2"));
    }

    @Test
    void updateReemplazaCamposYRespetaId() {
        PersonaSuspendido existente = new PersonaSuspendido(7L, new BigDecimal("10"), 2, 1, 3, (byte) 0);
        when(repository.findByPersonaSuspendidoId(7L)).thenReturn(Optional.of(existente));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        PersonaSuspendido cambio = new PersonaSuspendido(null, new BigDecimal("11"), 4, 2, 5, (byte) 1);

        PersonaSuspendido result = service.update(cambio, 7L);

        ArgumentCaptor<PersonaSuspendido> captor = ArgumentCaptor.forClass(PersonaSuspendido.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPersonaSuspendidoId()).isEqualTo(7L);
        assertThat(captor.getValue().getPersonaId()).isEqualByComparingTo("11");
        assertThat(captor.getValue().getDocumentoId()).isEqualTo(4);
        assertThat(captor.getValue().getFacultadId()).isEqualTo(2);
        assertThat(captor.getValue().getGeograficaId()).isEqualTo(5);
        assertThat(captor.getValue().getNotificado()).isEqualTo((byte) 1);
        assertThat(result.getNotificado()).isEqualTo((byte) 1);
    }

    @Test
    void updateInexistenteLanzaExcepcionYDeleteBorra() {
        when(repository.findByPersonaSuspendidoId(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(new PersonaSuspendido(), 7L))
                .isInstanceOf(PersonaSuspendidoException.class);
        service.delete(7L);
        verify(repository).deleteByPersonaSuspendidoId(7L);
    }

}
