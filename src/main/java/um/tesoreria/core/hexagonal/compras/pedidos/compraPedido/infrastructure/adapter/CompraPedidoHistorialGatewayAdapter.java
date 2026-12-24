package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out.CompraPedidoHistorialGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoHistorial.domain.ports.in.RegistrarCompraPedidoHistorialUseCase;

@Component
@RequiredArgsConstructor
public class CompraPedidoHistorialGatewayAdapter implements CompraPedidoHistorialGateway {

    private final RegistrarCompraPedidoHistorialUseCase registrarCompraPedidoHistorialUseCase;

    @Override
    public void registrar(Integer compraPedidoId, String estado, Integer usuarioId, String observacion) {
        registrarCompraPedidoHistorialUseCase.registrar(compraPedidoId, estado, usuarioId, observacion);
    }

}
