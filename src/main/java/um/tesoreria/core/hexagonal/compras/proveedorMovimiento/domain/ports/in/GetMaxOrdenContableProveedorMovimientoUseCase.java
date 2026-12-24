package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in;

import java.time.OffsetDateTime;

public interface GetMaxOrdenContableProveedorMovimientoUseCase {
    int maxOrdenContable(OffsetDateTime fechaContable);
}
