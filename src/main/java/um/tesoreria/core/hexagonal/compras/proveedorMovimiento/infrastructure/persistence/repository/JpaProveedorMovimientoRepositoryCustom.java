package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.repository;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.FacturaPendienteMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public interface JpaProveedorMovimientoRepositoryCustom {

    List<FacturaPendienteMovimiento> findForFacturaPendiente(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta);

    Map<Long, OffsetDateTime> findFechasComprobanteDesde(OffsetDateTime fechaDesde);

    List<Long> findOrdenPagoIds(OffsetDateTime fechaDesde,
                                OffsetDateTime fechaHasta,
                                OffsetDateTime desde,
                                OffsetDateTime hastaExclusivo,
                                Integer geograficaId,
                                Integer proveedorId);

    List<ProveedorMovimientoOrdenPago> findOrdenesPago(List<Long> proveedorMovimientoIds,
                                                       String texto,
                                                       List<Long> idsPorTitular);

}
