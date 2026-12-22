package um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacionTramo.domain.ports.in;

import java.math.BigDecimal;
import java.util.Optional;

public interface ResolverMinimoCotizacionesUseCase {

    Optional<Integer> resolverMinimo(Integer ejercicioId, BigDecimal monto);

}
