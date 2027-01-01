package um.tesoreria.core.hexagonal.chequera.pagarFile.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.pagarFile.domain.model.PagarFileDeuda;

import java.time.OffsetDateTime;
import java.util.List;

public interface PagarFileDeudaGateway {

    int countByRango(OffsetDateTime desde, OffsetDateTime hasta);

    List<PagarFileDeuda> findByRango(OffsetDateTime desde, OffsetDateTime hasta, int page, int size);

}
