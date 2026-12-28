package um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

public interface GetProveedorPagosByFacturasUseCase {

    List<ProveedorPago> getProveedorPagosByFacturas(Collection<Long> facturaIds, OffsetDateTime fechaHasta);

}
