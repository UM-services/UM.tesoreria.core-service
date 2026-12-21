package um.tesoreria.core.hexagonal.umhub.reservaVacante.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.application.exception.ReservaVacanteException;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.DomicilioReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.PersonaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteGateway;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteRepository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindReservaVacanteUseCaseImplTest {

    private static final UUID RESERVA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");

    @Mock ReservaVacanteRepository repository;
    @Mock ReservaVacanteGateway gateway;
    @InjectMocks FindReservaVacanteUseCaseImpl useCase;

    @Test
    void enriqueceLaReservaConPersonaYDomicilio() {
        var reserva = ReservaVacante.builder().reservaVacanteId(RESERVA_ID).personaUniqueId(10L).build();
        var persona = PersonaReserva.builder().personaId(new BigDecimal("30712345")).documentoId(1).build();
        var domicilio = DomicilioReserva.builder().emailPersonal("ana@example.com").build();
        when(repository.findByReservaVacanteId(RESERVA_ID)).thenReturn(Optional.of(reserva));
        when(gateway.findPersonaByUniqueId(10L)).thenReturn(persona);
        when(gateway.findDomicilioByUnique(new BigDecimal("30712345"), 1)).thenReturn(domicilio);

        var result = useCase.findByReservaVacanteId(RESERVA_ID);

        assertThat(result.getPersona()).isSameAs(persona);
        assertThat(result.getDomicilio()).isSameAs(domicilio);
    }

    @Test
    void reservaInexistenteLanzaExcepcion() {
        when(repository.findByReservaVacanteId(RESERVA_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.findByReservaVacanteId(RESERVA_ID))
                .isInstanceOf(ReservaVacanteException.class);
        verifyNoInteractions(gateway);
    }
}
