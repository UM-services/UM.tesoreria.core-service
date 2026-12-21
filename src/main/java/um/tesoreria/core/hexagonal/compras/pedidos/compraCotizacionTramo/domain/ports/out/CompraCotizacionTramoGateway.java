package um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacionTramo.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacionTramo.domain.model.ReferenciaCotizacion;

import java.util.Optional;

public interface CompraCotizacionTramoGateway {
    Optional<ReferenciaCotizacion> findReferencia(Integer ejercicioId);
}
