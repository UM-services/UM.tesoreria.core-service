package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out;

public interface CompraPedidoHistorialGateway {

    void registrar(Integer compraPedidoId, String estado, Integer usuarioId, String observacion);

}
