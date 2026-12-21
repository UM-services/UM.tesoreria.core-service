package um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in;

import java.util.List;

public interface GetProveedorValorIdsByProveedorMovimientoIdUseCase {

    List<Long> getProveedorValorIds(Long proveedorMovimientoId);
}
