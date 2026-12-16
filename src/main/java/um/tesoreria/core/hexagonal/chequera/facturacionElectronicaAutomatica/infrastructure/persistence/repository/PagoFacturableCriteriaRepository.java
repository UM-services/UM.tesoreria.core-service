package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.repository;

import java.time.OffsetDateTime;
import java.util.List;

public interface PagoFacturableCriteriaRepository {

    List<Long> findCandidatos(OffsetDateTime desde, OffsetDateTime hasta, int tipoPagoMinimo,
                              Long afterId, int limite);
}
