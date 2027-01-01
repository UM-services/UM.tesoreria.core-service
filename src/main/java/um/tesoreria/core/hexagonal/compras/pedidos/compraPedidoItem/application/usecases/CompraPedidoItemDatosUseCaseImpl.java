package um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.domain.model.CompraPedidoItem;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.domain.ports.in.CompraPedidoItemDatosUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.domain.ports.in.CreateCompraPedidoItemsUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.domain.ports.in.DeleteCompraPedidoItemsByPedidoUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.domain.ports.in.GetCompraPedidoItemsByPedidoUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.domain.ports.out.CompraPedidoItemRepository;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CompraPedidoItemDatosUseCaseImpl implements CompraPedidoItemDatosUseCase {

    private final CreateCompraPedidoItemsUseCase createCompraPedidoItemsUseCase;
    private final GetCompraPedidoItemsByPedidoUseCase getCompraPedidoItemsByPedidoUseCase;
    private final DeleteCompraPedidoItemsByPedidoUseCase deleteCompraPedidoItemsByPedidoUseCase;
    private final CompraPedidoItemRepository compraPedidoItemRepository;

    @Override
    public void reemplazarItems(Integer compraPedidoId, List<ItemDatos> items) {
        deleteCompraPedidoItemsByPedidoUseCase.deleteByPedido(compraPedidoId);
        if (items == null || items.isEmpty()) {
            return;
        }
        List<CompraPedidoItem> domainItems = items.stream()
                .map(item -> CompraPedidoItem.builder()
                        .compraPedidoItemId(item.compraPedidoItemId())
                        .compraPedidoId(compraPedidoId)
                        .orden(item.orden())
                        .cantidad(item.cantidad())
                        .unidad(item.unidad())
                        .descripcion(item.descripcion())
                        .especificaciones(item.especificaciones())
                        .referenciaWeb(item.referenciaWeb())
                        .build())
                .toList();
        createCompraPedidoItemsUseCase.crear(domainItems);
    }

    @Override
    public List<ItemDatos> findByPedido(Integer compraPedidoId) {
        return getCompraPedidoItemsByPedidoUseCase.getByPedido(compraPedidoId).stream()
                .map(CompraPedidoItemDatosUseCaseImpl::toDatos)
                .toList();
    }

    @Override
    public List<ItemDatos> findByIds(Collection<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return compraPedidoItemRepository.findByIds(ids).stream()
                .map(CompraPedidoItemDatosUseCaseImpl::toDatos)
                .toList();
    }

    @Override
    public long countByPedido(Integer compraPedidoId) {
        return compraPedidoItemRepository.findByCompraPedidoId(compraPedidoId).size();
    }

    private static ItemDatos toDatos(CompraPedidoItem item) {
        return new ItemDatos(item.getCompraPedidoItemId(), item.getCompraPedidoId(), item.getOrden(),
                item.getCantidad(), item.getUnidad(), item.getDescripcion(), item.getEspecificaciones(),
                item.getReferenciaWeb());
    }

}
