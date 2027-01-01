package um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.FindActiveByReservaVacanteIdUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.CreateDomicilioReservaVacanteUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.CreatePersonaReservaVacanteUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.umhub.campanha.domain.model.Campanha;
import um.tesoreria.core.hexagonal.umhub.campanha.domain.ports.in.GetCampanhaByIdUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.CampanhaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.DomicilioReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.PersonaReserva;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservaVacanteGatewayAdapterTest {

    private static final UUID RESERVA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    private static final UUID CAMPANHA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

    @Mock GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    @Mock GetPersonaByUniqueIdUseCase getPersonaByUniqueIdUseCase;
    @Mock CreatePersonaReservaVacanteUseCase createPersonaReservaVacanteUseCase;
    @Mock GetDomicilioByUniqueUseCase getDomicilioByUniqueUseCase;
    @Mock CreateDomicilioReservaVacanteUseCase createDomicilioReservaVacanteUseCase;
    @Mock GetCampanhaByIdUseCase getCampanhaByIdUseCase;
    @Mock FindActiveByReservaVacanteIdUseCase findActiveByReservaVacanteIdUseCase;

    @InjectMocks ReservaVacanteGatewayAdapter adapter;

    @Test
    void mapeaPersonaYDomicilioEncontrados() {
        when(getPersonaByUniqueUseCase.findOptionalByUnique(new BigDecimal("30712345"), 1))
                .thenReturn(Optional.of(Persona.builder().uniqueId(10L).personaId(new BigDecimal("30712345"))
                        .documentoId(1).nombre("Ana").apellido("Pérez").build()));
        when(getDomicilioByUniqueUseCase.findOptionalByUnique(new BigDecimal("30712345"), 1))
                .thenReturn(Optional.of(Domicilio.builder().domicilioId(5L).personaId(new BigDecimal("30712345"))
                        .documentoId(1).emailPersonal("ana@example.com").build()));

        var persona = adapter.findPersona(new BigDecimal("30712345"), 1).orElseThrow();
        var domicilio = adapter.findDomicilio(new BigDecimal("30712345"), 1).orElseThrow();

        assertThat(persona.getUniqueId()).isEqualTo(10L);
        assertThat(persona.getNombre()).isEqualTo("Ana");
        assertThat(domicilio.getDomicilioId()).isEqualTo(5L);
        assertThat(domicilio.getEmailPersonal()).isEqualTo("ana@example.com");
    }

    @Test
    void delegaElAltaDePersonaYDomicilioConLosDatosDelReadModel() {
        when(createPersonaReservaVacanteUseCase.create(any()))
                .thenReturn(Persona.builder().uniqueId(10L).personaId(new BigDecimal("30712345"))
                        .documentoId(1).nombre("Ana").apellido("Pérez").build());
        when(createDomicilioReservaVacanteUseCase.create(any()))
                .thenReturn(Domicilio.builder().domicilioId(5L).personaId(new BigDecimal("30712345"))
                        .documentoId(1).emailPersonal("ana@example.com").build());

        var persona = adapter.savePersona(PersonaReserva.builder().personaId(new BigDecimal("30712345"))
                .documentoId(1).nombre("Ana").apellido("Pérez").build());
        var domicilio = adapter.saveDomicilio(DomicilioReserva.builder().personaId(new BigDecimal("30712345"))
                .documentoId(1).emailPersonal("ana@example.com").build());

        assertThat(persona.getUniqueId()).isEqualTo(10L);
        assertThat(domicilio.getDomicilioId()).isEqualTo(5L);
        verify(createPersonaReservaVacanteUseCase).create(new CreatePersonaReservaVacanteUseCase.Request(
                new BigDecimal("30712345"), 1, "Pérez", "Ana"));
        verify(createDomicilioReservaVacanteUseCase).create(new CreateDomicilioReservaVacanteUseCase.Request(
                new BigDecimal("30712345"), 1, "ana@example.com"));
    }

    @Test
    void mapeaCampanhaYBuscaPorUniqueId() {
        when(getCampanhaByIdUseCase.getCampanhaById(CAMPANHA_ID))
                .thenReturn(Optional.of(Campanha.builder().campanhaId(CAMPANHA_ID).nombre("Verano")
                        .valorReserva(new BigDecimal("10000")).build()));
        when(getPersonaByUniqueIdUseCase.findByUniqueId(10L))
                .thenReturn(Persona.builder().uniqueId(10L).personaId(new BigDecimal("30712345"))
                        .documentoId(1).nombre("Ana").apellido("Pérez").build());

        var campanha = adapter.findCampanha(CAMPANHA_ID).orElseThrow();
        var persona = adapter.findPersonaByUniqueId(10L);

        assertThat(campanha).isInstanceOf(CampanhaReserva.class);
        assertThat(campanha.getValorReserva()).isEqualByComparingTo("10000");
        assertThat(persona.getUniqueId()).isEqualTo(10L);
    }

    @Test
    void obtieneElInitPointDelContextoActivo() {
        when(findActiveByReservaVacanteIdUseCase.findActiveByReservaVacanteId(RESERVA_ID))
                .thenReturn(MercadoPagoContext.builder().initPoint("https://mp.example/init").build());

        assertThat(adapter.findInitPoint(RESERVA_ID)).isEqualTo("https://mp.example/init");
    }
}
