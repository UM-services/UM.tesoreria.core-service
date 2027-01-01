package um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.infrastructure.persistence.adapter;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.domain.model.CompraCotizacionPendiente;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.domain.ports.out.PedidoItemsPendientesPort;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.infrastructure.persistence.entity.CompraCotizacionEntity;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.infrastructure.persistence.entity.CompraCotizacionItemEntity;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.in.FindPedidosAutorizadosUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.domain.ports.in.CompraPedidoItemDatosUseCase;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Ítems de pedidos {@code AUTORIZADO_PRESUPUESTO} que todavía no integran ningún proceso de
 * cotización vigente (exclusividad D-COTZ-4). Compone puertos públicos de pedidos e ítems y
 * conserva la consulta de procesos en las entidades propias de este slice.
 */
@Component
@RequiredArgsConstructor
public class JpaPedidoItemsPendientesAdapter implements PedidoItemsPendientesPort {

    private static final String ESTADO_ANULADA = "ANULADA";

    private final EntityManager entityManager;
    private final FindPedidosAutorizadosUseCase findPedidosAutorizadosUseCase;
    private final CompraPedidoItemDatosUseCase compraPedidoItemDatosUseCase;

    @Override
    public List<CompraCotizacionPendiente> listar(Integer ejercicioId, List<Integer> dependenciaIds) {
        Set<Integer> cotizados = itemIdsEnCotizacion();
        return findPedidosAutorizadosUseCase.listar(ejercicioId, dependenciaIds).stream()
                .flatMap(pedido -> compraPedidoItemDatosUseCase.findByPedido(pedido.compraPedidoId()).stream()
                        .filter(item -> item.compraPedidoItemId() == null
                                || !cotizados.contains(item.compraPedidoItemId()))
                        .map(item -> new CompraCotizacionPendiente(
                                item.compraPedidoItemId(),
                                pedido.compraPedidoId(),
                                pedido.numero(),
                                pedido.dependenciaId(),
                                item.orden(),
                                item.cantidad(),
                                item.unidad(),
                                item.descripcion(),
                                item.especificaciones(),
                                item.referenciaWeb())))
                .sorted(Comparator.comparing(CompraCotizacionPendiente::compraPedidoId)
                        .thenComparing(CompraCotizacionPendiente::orden,
                                Comparator.nullsFirst(Comparator.naturalOrder())))
                .toList();
    }

    private Set<Integer> itemIdsEnCotizacion() {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Integer> query = builder.createQuery(Integer.class);
        Root<CompraCotizacionItemEntity> item = query.from(CompraCotizacionItemEntity.class);
        Subquery<Long> procesosVigentes = query.subquery(Long.class);
        Root<CompraCotizacionEntity> proceso = procesosVigentes.from(CompraCotizacionEntity.class);
        procesosVigentes.select(proceso.get("compraCotizacionId"))
                .where(builder.notEqual(proceso.get("estado"), ESTADO_ANULADA));
        query.select(item.get("compraPedidoItemId"))
                .where(item.get("compraCotizacionId").in(procesosVigentes));
        Set<Integer> result = new HashSet<>();
        for (Integer itemId : entityManager.createQuery(query).getResultList()) {
            if (itemId != null) {
                result.add(itemId);
            }
        }
        return result;
    }

}
