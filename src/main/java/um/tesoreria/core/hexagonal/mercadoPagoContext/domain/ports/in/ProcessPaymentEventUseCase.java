package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in;

import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.PagoProcesadoEvento;

public interface ProcessPaymentEventUseCase {

    void processPaymentEvent(PagoProcesadoEvento event);

}
