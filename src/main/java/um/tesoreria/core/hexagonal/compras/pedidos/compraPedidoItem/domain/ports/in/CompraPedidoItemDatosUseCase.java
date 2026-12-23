package um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.domain.ports.in;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * Contrato público del detalle del pedido para los demás slices del subdominio.
 * Expone datos planos para no filtrar el modelo interno.
 */
public interface CompraPedidoItemDatosUseCase {

    record ItemDatos(Integer compraPedidoItemId, Integer compraPedidoId, Integer orden, BigDecimal cantidad,
                     String unidad, String descripcion, String especificaciones, String referenciaWeb) {
    }

    void reemplazarItems(Integer compraPedidoId, List<ItemDatos> items);

    List<ItemDatos> findByPedido(Integer compraPedidoId);

    List<ItemDatos> findByIds(Collection<Integer> ids);

    long countByPedido(Integer compraPedidoId);

}
