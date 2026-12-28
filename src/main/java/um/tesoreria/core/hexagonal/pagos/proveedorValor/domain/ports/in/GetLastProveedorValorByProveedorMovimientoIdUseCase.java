package um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;

import java.util.Optional;

public interface GetLastProveedorValorByProveedorMovimientoIdUseCase {

    Optional<ProveedorValor> getLastProveedorValorByProveedorMovimientoId(Long proveedorMovimientoId);
}
