package um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.in.CompraFormalizacionProcesoUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.domain.ports.in.CompraPedidoItemDatosUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.domain.ports.out.CompraRecepcionPedidoPort;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Pedido de origen de cada ítem de la Orden de Compra: compone la lectura pública de la OC y la
 * de los ítems del pedido para resolver qué pedidos se completan con la entrega.
 */
@Component
@RequiredArgsConstructor
public class JpaCompraRecepcionPedidoAdapter implements CompraRecepcionPedidoPort {

    private final CompraFormalizacionProcesoUseCase compraFormalizacionProcesoUseCase;
    private final CompraPedidoItemDatosUseCase compraPedidoItemDatosUseCase;

    @Override
    public Map<Long, Integer> pedidoIdsByFormalizacionItem(Long compraFormalizacionId) {
        var oc = compraFormalizacionProcesoUseCase.getById(compraFormalizacionId).orElse(null);
        if (oc == null || oc.getItems() == null || oc.getItems().isEmpty()) {
            return Map.of();
        }
        var items = oc.getItems();
        Set<Integer> pedidoItemIds = new LinkedHashSet<>();
        for (var item : items) {
            if (item.getCompraPedidoItemId() != null) {
                pedidoItemIds.add(item.getCompraPedidoItemId());
            }
        }
        Map<Integer, Integer> pedidoPorItem = new LinkedHashMap<>();
        compraPedidoItemDatosUseCase.findByIds(pedidoItemIds).forEach(item -> {
            if (item.compraPedidoItemId() != null) {
                pedidoPorItem.put(item.compraPedidoItemId(), item.compraPedidoId());
            }
        });
        Map<Long, Integer> pedidos = new LinkedHashMap<>();
        for (var item : items) {
            Integer pedidoId = item.getCompraPedidoItemId() == null ? null
                    : pedidoPorItem.get(item.getCompraPedidoItemId());
            if (pedidoId != null) {
                pedidos.put(item.getCompraFormalizacionItemId(), pedidoId);
            }
        }
        return pedidos;
    }

}
