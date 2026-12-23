package um.tesoreria.core.hexagonal.umhub.reservaVacante.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.application.service.ReservaVacanteRegistrada;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.application.service.ReservaVacanteRegistroService;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.SolicitudReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacantePreferenceGateway;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateReservaVacanteUseCaseImplTest {

    private static final UUID CAMPANHA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID RESERVA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    private static final Long CONTEXTO_ID = 77L;

    @Mock
    private ReservaVacanteRegistroService registroService;
    @Mock
    private ReservaVacantePreferenceGateway preferenceGateway;

    @InjectMocks
    private CreateReservaVacanteUseCaseImpl useCase;

    @Test
    void documentoNullDevuelveBadRequestYNoPersisteNada() {
        var solicitud = solicitud(null);

        assertBadRequest(() -> useCase.createReservaVacante(solicitud));
        verifyNoInteractions(registroService, preferenceGateway);
    }

    @Test
    void documentoVacioDevuelveBadRequest() {
        assertBadRequest(() -> useCase.createReservaVacante(solicitud("   ")));
    }

    @Test
    void documentoSinDigitosDevuelveBadRequest() {
        var solicitud = solicitud("abc-xyz");

        assertBadRequest(() -> useCase.createReservaVacante(solicitud));
        verifyNoInteractions(registroService, preferenceGateway);
    }

    @Test
    void faltaTipoDocumentoDevuelveBadRequest() {
        var solicitud = new SolicitudReservaVacante(null, "30123456", "Ana", "Pérez", "ana@example.com", CAMPANHA_ID,
                null);

        assertBadRequest(() -> useCase.createReservaVacante(solicitud));
    }

    @Test
    void faltaCampanhaDevuelveBadRequest() {
        var solicitud = new SolicitudReservaVacante(1, "30123456", "Ana", "Pérez", "ana@example.com", null, null);

        assertBadRequest(() -> useCase.createReservaVacante(solicitud));
    }

    @Test
    void normalizaElDocumentoRegistraYPideLaPreferenciaDespuesDelRegistro() {
        var solicitud = solicitud("30.712.345");
        var reserva = reservaPendiente();
        when(registroService.registrar(solicitud, new BigDecimal("30712345")))
                .thenReturn(new ReservaVacanteRegistrada(reserva, CONTEXTO_ID));

        var result = useCase.createReservaVacante(solicitud);

        assertThat(result).isSameAs(reserva);
        verify(registroService).registrar(solicitud, new BigDecimal("30712345"));
        verify(preferenceGateway).createPreference(CONTEXTO_ID, reserva);
    }

    @Test
    void siFallaLaPreferenciaMarcaLaReservaComoFallidaYPropagaElError() {
        var solicitud = solicitud("30.712.345");
        var reserva = reservaPendiente();
        var error = new RuntimeException("mercadopago caido");
        when(registroService.registrar(solicitud, new BigDecimal("30712345")))
                .thenReturn(new ReservaVacanteRegistrada(reserva, CONTEXTO_ID));
        doThrow(error).when(preferenceGateway).createPreference(CONTEXTO_ID, reserva);

        assertThatThrownBy(() -> useCase.createReservaVacante(solicitud)).isSameAs(error);

        verify(registroService).marcarPreferenciaFallida(RESERVA_ID);
    }

    @Test
    void siFallaLaCompensacionNoTapaElErrorOriginal() {
        var solicitud = solicitud("30.712.345");
        var reserva = reservaPendiente();
        var error = new RuntimeException("mercadopago caido");
        when(registroService.registrar(solicitud, new BigDecimal("30712345")))
                .thenReturn(new ReservaVacanteRegistrada(reserva, CONTEXTO_ID));
        doThrow(error).when(preferenceGateway).createPreference(CONTEXTO_ID, reserva);
        doThrow(new IllegalStateException("fallo la compensacion"))
                .when(registroService).marcarPreferenciaFallida(RESERVA_ID);

        assertThatThrownBy(() -> useCase.createReservaVacante(solicitud)).isSameAs(error);

        verify(registroService).marcarPreferenciaFallida(RESERVA_ID);
    }

    @Test
    void elCasoDeUsoNoAbreTransaccionPorqueLaPreferenciaVaDespuesDelCommit() throws NoSuchMethodException {
        var method = CreateReservaVacanteUseCaseImpl.class
                .getMethod("createReservaVacante", SolicitudReservaVacante.class);

        assertThat(method.getAnnotation(Transactional.class)).isNull();
    }

    private ReservaVacante reservaPendiente() {
        return ReservaVacante.builder()
                .reservaVacanteId(RESERVA_ID)
                .campanhaId(CAMPANHA_ID)
                .estado(ReservaVacante.ESTADO_PENDIENTE)
                .importe(new BigDecimal("10000"))
                .build();
    }

    private SolicitudReservaVacante solicitud(String numeroDocumento) {
        return new SolicitudReservaVacante(1, numeroDocumento, "Ana", "Pérez", "ana@example.com", CAMPANHA_ID, null);
    }

    private void assertBadRequest(org.assertj.core.api.ThrowableAssert.ThrowingCallable action) {
        assertThatThrownBy(action)
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
    }
}
