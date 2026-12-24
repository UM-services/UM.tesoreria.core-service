package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out;

import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoChequeraCuota;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoReservaVacante;

import java.util.Optional;
import java.util.UUID;

public interface MercadoPagoContextoReferenciaGateway {

    Optional<MercadoPagoChequeraCuota> findChequeraCuota(Long chequeraCuotaId);

    Optional<MercadoPagoReservaVacante> findReservaVacante(UUID reservaVacanteId);

}
