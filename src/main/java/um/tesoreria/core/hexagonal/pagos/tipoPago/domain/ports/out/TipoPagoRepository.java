package um.tesoreria.core.hexagonal.pagos.tipoPago.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.model.TipoPago;
import java.util.List;
import java.util.Optional;

public interface TipoPagoRepository {
    List<TipoPago> findAll();
}
