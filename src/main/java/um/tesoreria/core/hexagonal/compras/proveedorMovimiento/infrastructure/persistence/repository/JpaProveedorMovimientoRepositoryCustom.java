package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.repository;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.FacturaPendienteMovimiento;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public interface JpaProveedorMovimientoRepositoryCustom {

    List<FacturaPendienteMovimiento> findForFacturaPendiente(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta);

    Map<Long, OffsetDateTime> findFechasComprobanteDesde(OffsetDateTime fechaDesde);

}
