package um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in;

import java.util.List;

public interface DeleteProveedorValorUseCase {

    void deleteByProveedorValorId(Long proveedorValorId);

    void deleteAllByProveedorValorIdIn(List<Long> proveedorValorIds);
}
