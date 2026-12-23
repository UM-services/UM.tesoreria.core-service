package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedidoItemDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out.CompraPedidoItemGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.domain.ports.in.CompraPedidoItemDatosUseCase;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CompraPedidoItemGatewayAdapter implements CompraPedidoItemGateway {

    private final CompraPedidoItemDatosUseCase compraPedidoItemDatosUseCase;

    @Override
    public void reemplazarItems(Integer compraPedidoId, List<CompraPedidoItemDatos> items) {
        List<CompraPedidoItemDatosUseCase.ItemDatos> datos = items == null ? List.of()
                : items.stream()
                        .map(item -> new CompraPedidoItemDatosUseCase.ItemDatos(
                                item.getCompraPedidoItemId(), compraPedidoId, item.getOrden(), item.getCantidad(),
                                item.getUnidad(), item.getDescripcion(), item.getEspecificaciones(),
                                item.getReferenciaWeb()))
                        .toList();
        compraPedidoItemDatosUseCase.reemplazarItems(compraPedidoId, datos);
    }

    @Override
    public List<CompraPedidoItemDatos> getByPedido(Integer compraPedidoId) {
        return compraPedidoItemDatosUseCase.findByPedido(compraPedidoId).stream()
                .map(item -> CompraPedidoItemDatos.builder()
                        .compraPedidoItemId(item.compraPedidoItemId())
                        .compraPedidoId(item.compraPedidoId())
                        .orden(item.orden())
                        .cantidad(item.cantidad())
                        .unidad(item.unidad())
                        .descripcion(item.descripcion())
                        .especificaciones(item.especificaciones())
                        .referenciaWeb(item.referenciaWeb())
                        .build())
                .toList();
    }

}
