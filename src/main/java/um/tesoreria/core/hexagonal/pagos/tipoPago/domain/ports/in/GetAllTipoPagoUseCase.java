package um.tesoreria.core.hexagonal.pagos.tipoPago.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.model.TipoPago;
import java.util.List;

public interface GetAllTipoPagoUseCase {
    List<TipoPago> getAllTipoPago();
}
