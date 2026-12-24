package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.in;

import java.util.List;

/** Pedidos en estado {@code AUTORIZADO_PRESUPUESTO} para la bandeja de cotizaciones. */
public interface FindPedidosAutorizadosUseCase {

    record PedidoAutorizado(Integer compraPedidoId, String numero, Integer dependenciaId) {
    }

    List<PedidoAutorizado> listar(Integer ejercicioId, List<Integer> dependenciaIds);

}
