package um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPagoDesincronizado;

import java.util.List;

public interface ProveedorPagoSincronizacionQueryPort {

    List<ProveedorPagoDesincronizado> findDesincronizados();
}
