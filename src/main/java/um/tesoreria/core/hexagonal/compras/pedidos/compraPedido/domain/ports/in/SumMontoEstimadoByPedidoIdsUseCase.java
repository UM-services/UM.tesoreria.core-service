package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.in;

import java.math.BigDecimal;
import java.util.Collection;

public interface SumMontoEstimadoByPedidoIdsUseCase {

    BigDecimal sumMontoEstimado(Collection<Integer> compraPedidoIds);

}
