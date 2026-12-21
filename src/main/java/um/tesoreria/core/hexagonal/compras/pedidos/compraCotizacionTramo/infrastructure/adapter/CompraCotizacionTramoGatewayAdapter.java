package um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacionTramo.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacionTramo.domain.model.ReferenciaCotizacion;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacionTramo.domain.ports.out.CompraCotizacionTramoGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraReferencia.domain.ports.in.GetReferenciaByEjercicioUseCase;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompraCotizacionTramoGatewayAdapter implements CompraCotizacionTramoGateway {

    private final GetReferenciaByEjercicioUseCase getReferenciaByEjercicioUseCase;

    @Override
    public Optional<ReferenciaCotizacion> findReferencia(Integer ejercicioId) {
        return getReferenciaByEjercicioUseCase.getByEjercicioId(ejercicioId)
                .map(referencia -> new ReferenciaCotizacion(referencia.getEjercicioId(),
                        referencia.getImporte()));
    }
}
