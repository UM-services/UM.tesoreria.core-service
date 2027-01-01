package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedidoCriteria;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedidoEstado;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.in.FindPedidosAutorizadosUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.in.ListCompraPedidosUseCase;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FindPedidosAutorizadosUseCaseImpl implements FindPedidosAutorizadosUseCase {

    private final ListCompraPedidosUseCase listCompraPedidosUseCase;

    @Override
    public List<PedidoAutorizado> listar(Integer ejercicioId, List<Integer> dependenciaIds) {
        CompraPedidoCriteria criteria = new CompraPedidoCriteria(
                CompraPedidoEstado.AUTORIZADO_PRESUPUESTO, null, null, ejercicioId, null, null, dependenciaIds);
        return listCompraPedidosUseCase.listar(criteria).stream()
                .map(pedido -> new PedidoAutorizado(pedido.getCompraPedidoId(), pedido.getNumero(),
                        pedido.getDependenciaId()))
                .toList();
    }

}
