package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.in.SumMontoEstimadoByPedidoIdsUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out.CompraPedidoRepository;

import java.math.BigDecimal;
import java.util.Collection;

@Component
@RequiredArgsConstructor
public class SumMontoEstimadoByPedidoIdsUseCaseImpl implements SumMontoEstimadoByPedidoIdsUseCase {

    private final CompraPedidoRepository compraPedidoRepository;

    @Override
    public BigDecimal sumMontoEstimado(Collection<Integer> compraPedidoIds) {
        if (compraPedidoIds == null || compraPedidoIds.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return compraPedidoRepository.findByIds(compraPedidoIds).stream()
                .map(pedido -> pedido.getMontoEstimado() == null ? BigDecimal.ZERO : pedido.getMontoEstimado())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
