package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.FacturaPendienteMovimiento;

import java.time.OffsetDateTime;
import java.util.List;

public interface GetFacturaPendienteMovimientosUseCase {

    List<FacturaPendienteMovimiento> getFacturaPendienteMovimientos(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta);

}
