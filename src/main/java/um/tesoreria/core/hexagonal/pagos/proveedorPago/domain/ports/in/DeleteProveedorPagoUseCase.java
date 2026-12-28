package um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in;

import java.util.List;

public interface DeleteProveedorPagoUseCase {

    void deleteByProveedorPagoId(Long proveedorPagoId);

    void deleteAllByProveedorPagoIdIn(List<Long> proveedorPagoIds);
}
