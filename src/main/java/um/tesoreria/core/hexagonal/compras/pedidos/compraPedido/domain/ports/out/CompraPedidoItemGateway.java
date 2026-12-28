package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedidoItemDatos;

import java.util.List;

public interface CompraPedidoItemGateway {

    void reemplazarItems(Integer compraPedidoId, List<CompraPedidoItemDatos> items);

    List<CompraPedidoItemDatos> getByPedido(Integer compraPedidoId);

}
