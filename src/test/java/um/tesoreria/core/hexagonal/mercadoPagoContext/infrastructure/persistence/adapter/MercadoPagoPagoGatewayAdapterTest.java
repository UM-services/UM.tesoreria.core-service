package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import um.tesoreria.core.hexagonal.pagos.pago.domain.ports.in.PagoConsultaUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.in.FindReservaVacanteUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.in.UpdateReservaVacanteUseCase;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MercadoPagoPagoGatewayAdapterTest {

    @SuppressWarnings("unchecked")
    private final ObjectProvider<PagoConsultaUseCase> pagoProvider = mock(ObjectProvider.class);
    private final PagoConsultaUseCase pagoConsultaUseCase = mock(PagoConsultaUseCase.class);
    private final FindReservaVacanteUseCase findReservaUseCase = mock(FindReservaVacanteUseCase.class);
    private final UpdateReservaVacanteUseCase updateReservaUseCase = mock(UpdateReservaVacanteUseCase.class);
    private final MercadoPagoPagoGatewayAdapter adapter = new MercadoPagoPagoGatewayAdapter(
            pagoProvider, findReservaUseCase, updateReservaUseCase);

    @Test
    void registraElPagoYPoneLaReservaComoPagada() {
        when(pagoProvider.getObject()).thenReturn(pagoConsultaUseCase);
        adapter.registrarPagoMercadoPago(77L);
        verify(pagoConsultaUseCase).registraPagoMP(77L);

        UUID reservaId = UUID.randomUUID();
        var reserva = ReservaVacante.builder().reservaVacanteId(reservaId).estado("pendiente").build();
        when(findReservaUseCase.findByReservaVacanteId(reservaId)).thenReturn(reserva);

        adapter.marcarReservaComoPagada(reservaId);

        assertThat(reserva.getEstado()).isEqualTo("pagado");
        verify(updateReservaUseCase).update(reserva, reservaId);
    }

}
