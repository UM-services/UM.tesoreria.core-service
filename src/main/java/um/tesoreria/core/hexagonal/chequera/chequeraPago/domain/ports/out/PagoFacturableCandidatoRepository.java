package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out;

import java.time.OffsetDateTime;
import java.util.List;

public interface PagoFacturableCandidatoRepository {
    List<Long> findCandidatos(OffsetDateTime desde, OffsetDateTime hasta, int tipoPagoMinimo,
                              Long afterId, int limite);
}
