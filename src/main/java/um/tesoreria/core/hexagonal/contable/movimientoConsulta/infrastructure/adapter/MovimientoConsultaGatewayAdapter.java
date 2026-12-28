package um.tesoreria.core.hexagonal.contable.movimientoConsulta.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetNombresByProveedorIdsUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetAllComprobantesUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CountByFechaContableUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindLineasByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindLineasByFechaContableUseCase;
import um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.model.ComprobanteResumen;
import um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.model.CuentaResumen;
import um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.model.LineaMovimiento;
import um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.model.ProveedorResumen;
import um.tesoreria.core.hexagonal.contable.movimientoConsulta.domain.ports.out.MovimientoConsultaGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MovimientoConsultaGatewayAdapter implements MovimientoConsultaGateway {

    private final CountByFechaContableUseCase countByFechaContableUseCase;
    private final FindLineasByFechaContableUseCase findLineasByFechaContableUseCase;
    private final FindLineasByAsientoUseCase findLineasByAsientoUseCase;
    private final GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;
    private final GetAllComprobantesUseCase getAllComprobantesUseCase;
    private final GetNombresByProveedorIdsUseCase getNombresByProveedorIdsUseCase;

    @Override
    public long countByFechaContable(OffsetDateTime desde, OffsetDateTime hasta) {
        return countByFechaContableUseCase.countByFechaContable(desde, hasta);
    }

    @Override
    public List<LineaMovimiento> findLineasByFechaContable(OffsetDateTime desde, OffsetDateTime hasta, int limite) {
        return findLineasByFechaContableUseCase.findLineasByFechaContable(desde, hasta, limite).stream()
                .map(linea -> new LineaMovimiento(linea.cuentaMovimientoId(), linea.fechaContable(),
                        linea.ordenContable(), linea.item(), linea.numeroCuenta(), linea.debita(), linea.importe(),
                        linea.concepto(), linea.comprobanteId(), linea.proveedorId(), linea.apertura()))
                .toList();
    }

    @Override
    public List<LineaMovimiento> findLineasByAsiento(OffsetDateTime desde, OffsetDateTime hasta, Integer orden) {
        return findLineasByAsientoUseCase.findLineasByAsiento(desde, hasta, orden).stream()
                .map(linea -> new LineaMovimiento(linea.cuentaMovimientoId(), linea.fechaContable(),
                        linea.ordenContable(), linea.item(), linea.numeroCuenta(), linea.debita(), linea.importe(),
                        linea.concepto(), linea.comprobanteId(), linea.proveedorId(), linea.apertura()))
                .toList();
    }

    @Override
    public List<CuentaResumen> findCuentas(List<BigDecimal> numerosCuenta) {
        return getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(numerosCuenta).stream()
                .map(cuenta -> new CuentaResumen(cuenta.getNumeroCuenta(), cuenta.getNombre()))
                .toList();
    }

    @Override
    public List<ComprobanteResumen> findComprobantes() {
        return getAllComprobantesUseCase.getAllComprobantes().stream()
                .map(comprobante -> new ComprobanteResumen(comprobante.getComprobanteId(),
                        comprobante.getDescripcion()))
                .toList();
    }

    @Override
    public List<ProveedorResumen> findProveedores(Collection<Integer> proveedorIds) {
        return getNombresByProveedorIdsUseCase.getNombresByProveedorIds(proveedorIds).stream()
                .map(proveedor -> new ProveedorResumen(proveedor.proveedorId(), proveedor.razonSocial(),
                        proveedor.cuit()))
                .toList();
    }
}
