package um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.model.ComprobanteResumen;
import um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.model.CuentaResumen;
import um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.model.LineaMovimiento;
import um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.model.ProveedorResumen;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

public interface MovimientoConsultaGateway {

    long countByFechaContable(OffsetDateTime desde, OffsetDateTime hasta);

    List<LineaMovimiento> findLineasByFechaContable(OffsetDateTime desde, OffsetDateTime hasta, int limite);

    List<LineaMovimiento> findLineasByAsiento(OffsetDateTime desde, OffsetDateTime hasta, Integer orden);

    List<CuentaResumen> findCuentas(List<BigDecimal> numerosCuenta);

    List<ComprobanteResumen> findComprobantes();

    List<ProveedorResumen> findProveedores(Collection<Integer> proveedorIds);
}
