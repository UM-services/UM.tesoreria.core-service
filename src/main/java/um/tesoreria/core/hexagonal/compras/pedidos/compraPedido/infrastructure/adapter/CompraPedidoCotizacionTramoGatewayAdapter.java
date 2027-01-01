package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out.CompraPedidoCotizacionTramoGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacionTramo.domain.ports.in.ResolverMinimoCotizacionesUseCase;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompraPedidoCotizacionTramoGatewayAdapter implements CompraPedidoCotizacionTramoGateway {

    private final ResolverMinimoCotizacionesUseCase resolverMinimoCotizacionesUseCase;

    @Override
    public Optional<Integer> resolverMinimo(Integer ejercicioId, BigDecimal monto) {
        return resolverMinimoCotizacionesUseCase.resolverMinimo(ejercicioId, monto);
    }

}
