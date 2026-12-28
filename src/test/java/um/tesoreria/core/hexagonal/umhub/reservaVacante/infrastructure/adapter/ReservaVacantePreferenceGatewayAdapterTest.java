package um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.CreateReservaVacanteContextUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.SendReservaVacantePreferenceUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.CampanhaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.DomicilioReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.PersonaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservaVacantePreferenceGatewayAdapterTest {

    private static final UUID RESERVA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    private static final UUID CAMPANHA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final OffsetDateTime VENCIMIENTO = OffsetDateTime.parse("2027-02-20T02:59:59Z");

    @Mock CreateReservaVacanteContextUseCase createContextUseCase;
    @Mock SendReservaVacantePreferenceUseCase sendPreferenceUseCase;

    @InjectMocks ReservaVacantePreferenceGatewayAdapter adapter;

    @Test
    void creaElContextoConLosDatosDeLaReserva() {
        var reserva = reserva();
        when(createContextUseCase.create(RESERVA_ID, VENCIMIENTO, new BigDecimal("10000"))).thenReturn(99L);

        var contextId = adapter.createContext(reserva);

        assertThat(contextId).isEqualTo(99L);
        verify(createContextUseCase).create(RESERVA_ID, VENCIMIENTO, new BigDecimal("10000"));
    }

    @Test
    void enviaLaPreferenciaConElContextoYElPayloadCompatible() {
        var reserva = reserva();

        adapter.createPreference(99L, reserva);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(sendPreferenceUseCase).send(org.mockito.ArgumentMatchers.eq(99L), captor.capture());
        assertThat(captor.getValue()).isInstanceOf(ReservaVacantePreferenciaPayload.class);
        var payload = (ReservaVacantePreferenciaPayload) captor.getValue();
        assertThat(payload.reservaVacanteId()).isEqualTo(RESERVA_ID);
        assertThat(payload.personaUniqueId()).isEqualTo(10L);
        assertThat(payload.campanhaId()).isEqualTo(CAMPANHA_ID);
        assertThat(payload.estado()).isEqualTo(ReservaVacante.ESTADO_PENDIENTE);
        assertThat(payload.persona().nombre()).isEqualTo("Ana");
        assertThat(payload.domicilio().emailPersonal()).isEqualTo("ana@example.com");
        assertThat(payload.campanha().nombre()).isEqualTo("Verano");
    }

    private ReservaVacante reserva() {
        return ReservaVacante.builder()
                .reservaVacanteId(RESERVA_ID)
                .personaUniqueId(10L)
                .campanhaId(CAMPANHA_ID)
                .estado(ReservaVacante.ESTADO_PENDIENTE)
                .importe(new BigDecimal("10000"))
                .vencimiento(VENCIMIENTO)
                .campanha(CampanhaReserva.builder()
                        .campanhaId(CAMPANHA_ID)
                        .nombre("Verano")
                        .activa((byte) 1)
                        .valorReserva(new BigDecimal("10000"))
                        .created(LocalDateTime.now())
                        .build())
                .persona(PersonaReserva.builder()
                        .uniqueId(10L)
                        .personaId(new BigDecimal("30712345"))
                        .documentoId(1)
                        .nombre("Ana")
                        .apellido("Pérez")
                        .build())
                .domicilio(DomicilioReserva.builder()
                        .domicilioId(5L)
                        .personaId(new BigDecimal("30712345"))
                        .documentoId(1)
                        .emailPersonal("ana@example.com")
                        .build())
                .build();
    }
}
