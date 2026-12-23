package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out.CompraPedidoSecuenciaGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoSecuencia.domain.ports.in.ReservarNumeroCompraPedidoUseCase;

@Component
@RequiredArgsConstructor
public class CompraPedidoSecuenciaGatewayAdapter implements CompraPedidoSecuenciaGateway {

    private final ReservarNumeroCompraPedidoUseCase reservarNumeroCompraPedidoUseCase;

    @Override
    public int reservarNumero(Integer ejercicioId, Integer anio) {
        return reservarNumeroCompraPedidoUseCase.reservarNumero(ejercicioId, anio);
    }

}
