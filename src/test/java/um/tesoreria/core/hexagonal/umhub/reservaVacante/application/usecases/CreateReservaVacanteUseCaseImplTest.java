package um.tesoreria.core.hexagonal.umhub.reservaVacante.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.client.tesoreria.mercadopago.PreferenceVacanteClient;
import um.tesoreria.core.hexagonal.personas.domicilio.application.service.DomicilioService;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.SavePersonaUseCase;
import um.tesoreria.core.hexagonal.umhub.campanha.application.service.CampanhaService;
import um.tesoreria.core.hexagonal.umhub.campanha.domain.model.Campanha;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteRepository;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.web.dto.ReservaVacanteRequest;
import um.tesoreria.core.model.dto.UMPreferenceMPDto;
import um.tesoreria.core.service.facade.MercadoPagoCoreService;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateReservaVacanteUseCaseImplTest {

    private static final UUID CAMPANHA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID RESERVA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");

    @Mock
    private ReservaVacanteRepository repository;
    @Mock
    private GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    @Mock
    private SavePersonaUseCase savePersonaUseCase;
    @Mock
    private DomicilioService domicilioService;
    @Mock
    private CampanhaService campanhaService;
    @Mock
    private MercadoPagoCoreService mercadoPagoCoreService;
    @Mock
    private PreferenceVacanteClient preferenceVacanteClient;

    @InjectMocks
    private CreateReservaVacanteUseCaseImpl useCase;

    @Test
    void documentoNullDevuelveBadRequestYNoPersisteNada() {
        var request = request(null);

        assertBadRequest(() -> useCase.createReservaVacante(request));
        verifyNoInteractions(getPersonaByUniqueUseCase, savePersonaUseCase, domicilioService, campanhaService,
                repository, mercadoPagoCoreService, preferenceVacanteClient);
    }

    @Test
    void documentoVacioDevuelveBadRequest() {
        assertBadRequest(() -> useCase.createReservaVacante(request("   ")));
    }

    @Test
    void documentoSinDigitosDevuelveBadRequest() {
        var request = request("abc-xyz");

        assertBadRequest(() -> useCase.createReservaVacante(request));
        verifyNoInteractions(getPersonaByUniqueUseCase, savePersonaUseCase, domicilioService, campanhaService,
                repository, mercadoPagoCoreService, preferenceVacanteClient);
    }

    @Test
    void faltaTipoDocumentoDevuelveBadRequest() {
        var request = request("30123456");
        request.setTipoDocumento(null);

        assertBadRequest(() -> useCase.createReservaVacante(request));
    }

    @Test
    void faltaCampanhaDevuelveBadRequest() {
        var request = request("30123456");
        request.setCampanhaId(null);

        assertBadRequest(() -> useCase.createReservaVacante(request));
    }

    @Test
    void normalizaElDocumentoYCreaLaReserva() {
        var request = request("30.712.345");
        var persona = Persona.builder()
                .uniqueId(10L)
                .personaId(new BigDecimal("30712345"))
                .documentoId(1)
                .nombre("Ana")
                .apellido("Pérez")
                .build();
        var domicilio = Domicilio.builder()
                .personaId(new BigDecimal("30712345"))
                .documentoId(1)
                .emailPersonal("ana@example.com")
                .build();
        var campanha = Campanha.builder()
                .campanhaId(CAMPANHA_ID)
                .valorReserva(new BigDecimal("10000"))
                .build();
        when(getPersonaByUniqueUseCase.findByUnique(new BigDecimal("30712345"), 1)).thenReturn(persona);
        when(domicilioService.findByUnique(new BigDecimal("30712345"), 1)).thenReturn(domicilio);
        when(campanhaService.getCampanhaById(CAMPANHA_ID)).thenReturn(Optional.of(campanha));
        when(repository.create(any())).thenAnswer(invocation -> {
            ReservaVacante reserva = invocation.getArgument(0);
            reserva.setReservaVacanteId(RESERVA_ID);
            return reserva;
        });
        when(mercadoPagoCoreService.createContextVacante(any())).thenReturn(UMPreferenceMPDto.builder().build());

        var result = useCase.createReservaVacante(request);

        assertThat(result.getReservaVacanteId()).isEqualTo(RESERVA_ID);
        assertThat(result.getEstado()).isEqualTo("pendiente");
        assertThat(result.getImporte()).isEqualByComparingTo("10000");
        assertThat(result.getPersona()).isSameAs(persona);
        assertThat(result.getDomicilio()).isSameAs(domicilio);
        assertThat(result.getCampanha()).isSameAs(campanha);
        verify(mercadoPagoCoreService).createContextVacante(result);
        verify(preferenceVacanteClient).createPreference(any());
    }

    @Test
    void laCreacionEsTransaccional() throws NoSuchMethodException {
        var method = CreateReservaVacanteUseCaseImpl.class
                .getMethod("createReservaVacante", ReservaVacanteRequest.class);

        assertThat(method.getAnnotation(Transactional.class)).isNotNull();
    }

    private ReservaVacanteRequest request(String numeroDocumento) {
        var request = new ReservaVacanteRequest();
        request.setTipoDocumento(1);
        request.setNumeroDocumento(numeroDocumento);
        request.setNombre("Ana");
        request.setApellido("Pérez");
        request.setEmail("ana@example.com");
        request.setCampanhaId(CAMPANHA_ID);
        return request;
    }

    private void assertBadRequest(org.assertj.core.api.ThrowableAssert.ThrowingCallable action) {
        assertThatThrownBy(action)
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
    }
}
