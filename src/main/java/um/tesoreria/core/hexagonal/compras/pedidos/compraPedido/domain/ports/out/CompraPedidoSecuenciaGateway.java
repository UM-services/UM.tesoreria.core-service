package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out;

public interface CompraPedidoSecuenciaGateway {

    int reservarNumero(Integer ejercicioId, Integer anio);

}
