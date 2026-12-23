package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in;

import java.time.OffsetDateTime;
import java.util.List;

public interface FindPagosFacturablesCandidatosUseCase {
    List<Long> findCandidatos(OffsetDateTime desde, OffsetDateTime hasta, int tipoPagoMinimo,
                              Long afterId, int limite);
}
