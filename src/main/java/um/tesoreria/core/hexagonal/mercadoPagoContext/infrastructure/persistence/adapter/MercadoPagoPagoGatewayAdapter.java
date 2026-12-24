package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoPagoGateway;
import um.tesoreria.core.hexagonal.pagos.pago.domain.ports.in.PagoConsultaUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.in.FindReservaVacanteUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.in.UpdateReservaVacanteUseCase;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MercadoPagoPagoGatewayAdapter implements MercadoPagoPagoGateway {

    private final ObjectProvider<PagoConsultaUseCase> pagoConsultaUseCaseProvider;
    private final FindReservaVacanteUseCase findReservaVacanteUseCase;
    private final UpdateReservaVacanteUseCase updateReservaVacanteUseCase;

    @Override
    public void registrarPagoMercadoPago(Long mercadoPagoContextId) {
        pagoConsultaUseCaseProvider.getObject().registraPagoMP(mercadoPagoContextId);
    }

    @Override
    public void marcarReservaComoPagada(UUID reservaVacanteId) {
        var reservaVacante = findReservaVacanteUseCase.findByReservaVacanteId(reservaVacanteId);
        reservaVacante.setEstado("pagado");
        updateReservaVacanteUseCase.update(reservaVacante, reservaVacanteId);
    }

}
