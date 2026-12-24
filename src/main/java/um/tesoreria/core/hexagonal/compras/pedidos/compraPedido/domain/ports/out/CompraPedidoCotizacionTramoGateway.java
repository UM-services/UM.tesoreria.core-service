package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out;

import java.math.BigDecimal;
import java.util.Optional;

public interface CompraPedidoCotizacionTramoGateway {

    Optional<Integer> resolverMinimo(Integer ejercicioId, BigDecimal monto);

}
