package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out;

import java.util.UUID;

public interface MercadoPagoPagoGateway {

    void registrarPagoMercadoPago(Long mercadoPagoContextId);

    void marcarReservaComoPagada(UUID reservaVacanteId);

}
