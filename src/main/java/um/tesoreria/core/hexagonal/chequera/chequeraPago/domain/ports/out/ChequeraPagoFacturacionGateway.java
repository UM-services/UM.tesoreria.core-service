package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out;

import java.util.List;
import java.util.Set;

public interface ChequeraPagoFacturacionGateway {

    Set<Long> findChequeraPagoIdsFacturados(List<Long> chequeraPagoIds);

}
