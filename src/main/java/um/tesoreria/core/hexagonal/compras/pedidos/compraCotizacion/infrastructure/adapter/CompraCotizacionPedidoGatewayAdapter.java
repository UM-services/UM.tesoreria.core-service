package um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.domain.ports.out.CompraCotizacionPedidoGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacionTramo.domain.ports.in.ResolverMinimoCotizacionesUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.in.CompraPedidoTransicionUseCase;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompraCotizacionPedidoGatewayAdapter implements CompraCotizacionPedidoGateway {

    private final ResolverMinimoCotizacionesUseCase resolverMinimoCotizacionesUseCase;
    private final CompraPedidoTransicionUseCase compraPedidoTransicionUseCase;

    @Override
    public Optional<Integer> resolverMinimo(Integer ejercicioId, BigDecimal monto) {
        return resolverMinimoCotizacionesUseCase.resolverMinimo(ejercicioId, monto);
    }

    @Override
    public void marcarEnCotizacion(Integer compraPedidoId) {
        compraPedidoTransicionUseCase.marcarEnCotizacion(compraPedidoId);
    }

    @Override
    public void marcarPendienteAdjudicacion(Integer compraPedidoId) {
        compraPedidoTransicionUseCase.marcarPendienteAdjudicacion(compraPedidoId);
    }

    @Override
    public void marcarAdjudicado(Integer compraPedidoId) {
        compraPedidoTransicionUseCase.marcarAdjudicado(compraPedidoId);
    }

    @Override
    public void marcarFormalizado(Integer compraPedidoId) {
        compraPedidoTransicionUseCase.marcarFormalizado(compraPedidoId);
    }

}
