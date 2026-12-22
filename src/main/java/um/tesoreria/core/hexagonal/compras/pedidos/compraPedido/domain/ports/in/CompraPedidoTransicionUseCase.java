package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedido;

/**
 * Contrato público de transiciones del pedido usadas por los slices del subdominio.
 * Cada operación conserva el registro de historial de la fachada.
 */
public interface CompraPedidoTransicionUseCase {

    CompraPedido marcarEnCotizacion(Integer compraPedidoId);

    CompraPedido marcarPendienteAdjudicacion(Integer compraPedidoId);

    CompraPedido marcarAdjudicado(Integer compraPedidoId);

    CompraPedido marcarFormalizado(Integer compraPedidoId);

    CompraPedido marcarRecepcionParcial(Integer compraPedidoId);

    CompraPedido marcarRecepcionado(Integer compraPedidoId, Integer usuarioId, String observacion);

}
