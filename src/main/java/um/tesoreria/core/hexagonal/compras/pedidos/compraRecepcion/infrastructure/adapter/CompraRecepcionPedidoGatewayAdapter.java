package um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.in.CompraPedidoTransicionUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.in.GetCompraPedidoByIdUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.domain.ports.out.CompraRecepcionPedidoGateway;

@Component
@RequiredArgsConstructor
public class CompraRecepcionPedidoGatewayAdapter implements CompraRecepcionPedidoGateway {

    private final CompraPedidoTransicionUseCase compraPedidoTransicionUseCase;
    private final GetCompraPedidoByIdUseCase getCompraPedidoByIdUseCase;

    @Override
    public void marcarRecepcionParcial(Integer compraPedidoId) {
        compraPedidoTransicionUseCase.marcarRecepcionParcial(compraPedidoId);
    }

    @Override
    public void marcarRecepcionado(Integer compraPedidoId, Integer usuarioId, String observacion) {
        compraPedidoTransicionUseCase.marcarRecepcionado(compraPedidoId, usuarioId, observacion);
    }

    @Override
    public boolean estaRecepcionado(Integer compraPedidoId) {
        return getCompraPedidoByIdUseCase.getById(compraPedidoId)
                .map(pedido -> pedido.getEstado() != null
                        && "RECEPCIONADO".equals(pedido.getEstado().name()))
                .orElse(false);
    }

}
