package um.tesoreria.core.hexagonal.umhub.reservaVacante.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.application.exception.ReservaVacanteException;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.CampanhaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.DomicilioReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.PersonaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.SolicitudReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteGateway;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacantePreferenceGateway;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteRepository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservaVacanteRegistroServiceTest {

    private static final UUID CAMPANHA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID RESERVA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    private static final Long CONTEXTO_ID = 77L;

    @Mock
    private ReservaVacanteRepository repository;
    @Mock
    private ReservaVacanteGateway gateway;
    @Mock
    private ReservaVacantePreferenceGateway preferenceGateway;

    @InjectMocks
    private ReservaVacanteRegistroService service;

    @Test
    void registraLaReservaConPersonaYDomicilioExistentesYCreaElContexto() {
        var solicitud = solicitud();
        var persona = PersonaReserva.builder()
                .uniqueId(10L)
                .personaId(new BigDecimal("30712345"))
                .documentoId(1)
                .nombre("Ana")
                .apellido("Pérez")
                .build();
        var domicilio = DomicilioReserva.builder()
                .personaId(new BigDecimal("30712345"))
                .documentoId(1)
                .emailPersonal("ana@example.com")
                .build();
        var campanha = CampanhaReserva.builder()
                .campanhaId(CAMPANHA_ID)
                .valorReserva(new BigDecimal("10000"))
                .build();
        when(gateway.findPersona(new BigDecimal("30712345"), 1)).thenReturn(Optional.of(persona));
        when(gateway.findDomicilio(new BigDecimal("30712345"), 1)).thenReturn(Optional.of(domicilio));
        when(gateway.findCampanha(CAMPANHA_ID)).thenReturn(Optional.of(campanha));
        when(repository.create(any())).thenAnswer(invocation -> {
            ReservaVacante reserva = invocation.getArgument(0);
            reserva.setReservaVacanteId(RESERVA_ID);
            return reserva;
        });
        when(preferenceGateway.createContext(any())).thenReturn(CONTEXTO_ID);

        var result = service.registrar(solicitud, new BigDecimal("30712345"));

        assertThat(result.mercadoPagoContextId()).isEqualTo(CONTEXTO_ID);
        var reserva = result.reservaVacante();
        assertThat(reserva.getReservaVacanteId()).isEqualTo(RESERVA_ID);
        assertThat(reserva.getEstado()).isEqualTo(ReservaVacante.ESTADO_PENDIENTE);
        assertThat(reserva.getImporte()).isEqualByComparingTo("10000");
        assertThat(reserva.getPersona()).isSameAs(persona);
        assertThat(reserva.getDomicilio()).isSameAs(domicilio);
        assertThat(reserva.getCampanha()).isSameAs(campanha);
        verify(preferenceGateway).createContext(reserva);
        verify(gateway, never()).savePersona(any());
        verify(gateway, never()).saveDomicilio(any());
    }

    @Test
    void creaPersonaYDomicilioCuandoNoExisten() {
        var solicitud = solicitud();
        var personaNueva = PersonaReserva.builder()
                .uniqueId(10L)
                .personaId(new BigDecimal("30712345"))
                .documentoId(1)
                .nombre("Ana")
                .apellido("Pérez")
                .build();
        var domicilioNuevo = DomicilioReserva.builder()
                .personaId(new BigDecimal("30712345"))
                .documentoId(1)
                .emailPersonal("ana@example.com")
                .build();
        var campanha = CampanhaReserva.builder()
                .campanhaId(CAMPANHA_ID)
                .valorReserva(new BigDecimal("10000"))
                .build();
        when(gateway.findPersona(new BigDecimal("30712345"), 1)).thenReturn(Optional.empty());
        when(gateway.savePersona(any())).thenReturn(personaNueva);
        when(gateway.findDomicilio(new BigDecimal("30712345"), 1)).thenReturn(Optional.empty());
        when(gateway.saveDomicilio(any())).thenReturn(domicilioNuevo);
        when(gateway.findCampanha(CAMPANHA_ID)).thenReturn(Optional.of(campanha));
        when(repository.create(any())).thenAnswer(invocation -> {
            ReservaVacante reserva = invocation.getArgument(0);
            reserva.setReservaVacanteId(RESERVA_ID);
            return reserva;
        });
        when(preferenceGateway.createContext(any())).thenReturn(CONTEXTO_ID);

        var result = service.registrar(solicitud, new BigDecimal("30712345"));

        assertThat(result.reservaVacante().getPersona()).isSameAs(personaNueva);
        assertThat(result.reservaVacante().getDomicilio()).isSameAs(domicilioNuevo);
        verify(gateway).savePersona(org.mockito.ArgumentMatchers.argThat(persona ->
                persona.getPersonaId().compareTo(new BigDecimal("30712345")) == 0
                        && persona.getDocumentoId() == 1
                        && "Pérez".equals(persona.getApellido())
                        && "Ana".equals(persona.getNombre())));
        verify(gateway).saveDomicilio(org.mockito.ArgumentMatchers.argThat(domicilio ->
                domicilio.getPersonaId().compareTo(new BigDecimal("30712345")) == 0
                        && domicilio.getDocumentoId() == 1
                        && "ana@example.com".equals(domicilio.getEmailPersonal())));
    }

    @Test
    void usaElImporteDeLaSolicitudCuandoEsDistintoDeCero() {
        var solicitud = new SolicitudReservaVacante(1, "30712345", "Ana", "Pérez", "ana@example.com", CAMPANHA_ID,
                new BigDecimal("12000"));
        var persona = PersonaReserva.builder().uniqueId(10L).personaId(new BigDecimal("30712345"))
                .documentoId(1).build();
        var campanha = CampanhaReserva.builder().campanhaId(CAMPANHA_ID).valorReserva(new BigDecimal("10000")).build();
        when(gateway.findPersona(new BigDecimal("30712345"), 1)).thenReturn(Optional.of(persona));
        when(gateway.findDomicilio(new BigDecimal("30712345"), 1))
                .thenReturn(Optional.of(DomicilioReserva.builder().build()));
        when(gateway.findCampanha(CAMPANHA_ID)).thenReturn(Optional.of(campanha));
        when(repository.create(any())).thenAnswer(invocation -> {
            ReservaVacante reserva = invocation.getArgument(0);
            reserva.setReservaVacanteId(RESERVA_ID);
            return reserva;
        });
        when(preferenceGateway.createContext(any())).thenReturn(CONTEXTO_ID);

        var result = service.registrar(solicitud, new BigDecimal("30712345"));

        assertThat(result.reservaVacante().getImporte()).isEqualByComparingTo("12000");
    }

    @Test
    void campanhaInexistenteLanzaReservaVacanteExceptionYNoPersiste() {
        var persona = PersonaReserva.builder().uniqueId(10L).personaId(new BigDecimal("30712345"))
                .documentoId(1).build();
        when(gateway.findPersona(new BigDecimal("30712345"), 1)).thenReturn(Optional.of(persona));
        when(gateway.findDomicilio(new BigDecimal("30712345"), 1))
                .thenReturn(Optional.of(DomicilioReserva.builder().build()));
        when(gateway.findCampanha(CAMPANHA_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registrar(solicitud(), new BigDecimal("30712345")))
                .isInstanceOf(ReservaVacanteException.class);

        verifyNoInteractions(repository, preferenceGateway);
    }

    @Test
    void marcaLaReservaComoPreferenciaFallida() {
        var reserva = ReservaVacante.builder()
                .reservaVacanteId(RESERVA_ID)
                .estado(ReservaVacante.ESTADO_PENDIENTE)
                .importe(new BigDecimal("10000"))
                .build();
        when(repository.findByReservaVacanteId(RESERVA_ID)).thenReturn(Optional.of(reserva));

        service.marcarPreferenciaFallida(RESERVA_ID);

        assertThat(reserva.getEstado()).isEqualTo(ReservaVacante.ESTADO_PREFERENCIA_FALLIDA);
        verify(repository).update(reserva, RESERVA_ID);
    }

    @Test
    void marcarPreferenciaFallidaSinReservaEsNoOp() {
        when(repository.findByReservaVacanteId(RESERVA_ID)).thenReturn(Optional.empty());

        service.marcarPreferenciaFallida(RESERVA_ID);

        verify(repository, never()).update(any(), any());
    }

    @Test
    void registroYCompensacionSonTransaccionales() throws NoSuchMethodException {
        var registrar = ReservaVacanteRegistroService.class
                .getMethod("registrar", SolicitudReservaVacante.class, BigDecimal.class);
        var compensar = ReservaVacanteRegistroService.class
                .getMethod("marcarPreferenciaFallida", UUID.class);

        assertThat(registrar.getAnnotation(Transactional.class)).isNotNull();
        assertThat(compensar.getAnnotation(Transactional.class)).isNotNull();
    }

    private SolicitudReservaVacante solicitud() {
        return new SolicitudReservaVacante(1, "30712345", "Ana", "Pérez", "ana@example.com", CAMPANHA_ID, null);
    }
}
