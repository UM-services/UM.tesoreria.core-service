package um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;

import java.util.Optional;

public interface GetProveedorValorByIdUseCase {

    Optional<ProveedorValor> getProveedorValorById(Long proveedorValorId);
}
