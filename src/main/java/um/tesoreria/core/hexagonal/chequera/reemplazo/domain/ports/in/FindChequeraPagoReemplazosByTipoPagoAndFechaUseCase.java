package um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraPagoReemplazo;

import java.time.OffsetDateTime;
import java.util.List;

public interface FindChequeraPagoReemplazosByTipoPagoAndFechaUseCase {

    List<ChequeraPagoReemplazo> findReemplazos(Integer tipoPagoId, OffsetDateTime fecha);
}
