package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboMessageCheck;

import java.util.Optional;
import java.util.UUID;

public interface ReciboMessageCheckRepository {

    Optional<ReciboMessageCheck> findByReciboMessageCheckId(UUID reciboMessageCheckId);

    ReciboMessageCheck save(ReciboMessageCheck reciboMessageCheck);

}
