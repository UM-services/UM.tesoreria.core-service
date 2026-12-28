package um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.domain.ports.out;

public interface CompraRecepcionPedidoGateway {

    void marcarRecepcionParcial(Integer compraPedidoId);

    void marcarRecepcionado(Integer compraPedidoId, Integer usuarioId, String observacion);

    boolean estaRecepcionado(Integer compraPedidoId);

}
