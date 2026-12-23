package um.tesoreria.core.hexagonal.contable.balance.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetAllComprobantesUseCase;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ComprobanteReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.CuentaReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.EjercicioReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ProveedorMovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ProveedorPagoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ProveedorValorReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SaldosCuenta;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ValorMovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ValorReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.ports.out.ContabilidadReportesGateway;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.ports.in.ContabilidadUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetAllCuentasUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasImputablesUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByNumeroCuentaAndFechaContableBetweenAndAperturaUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.FindAllEjercicioUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdFacturaUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValorByValorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientoByContableUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ContabilidadReportesGatewayAdapter implements ContabilidadReportesGateway {

    private final ContabilidadUseCase contabilidadUseCase;
    private final FindAllEjercicioUseCase findAllEjercicioUseCase;
    private final GetCuentaByNumeroCuentaUseCase getCuentaByNumeroCuentaUseCase;
    private final GetAllCuentasUseCase getAllCuentasUseCase;
    private final GetCuentasImputablesUseCase getCuentasImputablesUseCase;
    private final FindAllByNumeroCuentaAndFechaContableBetweenAndAperturaUseCase findMovimientosCuentaUseCase;
    private final GetAllComprobantesUseCase getAllComprobantesUseCase;
    private final GetProveedorPagosByProveedorMovimientoIdFacturaUseCase getProveedorPagosByFacturaUseCase;
    private final GetProveedorMovimientoByIdUseCase getProveedorMovimientoByIdUseCase;
    private final GetValorMovimientoByContableUseCase getValorMovimientoByContableUseCase;
    private final GetProveedorValorByValorMovimientoIdUseCase getProveedorValorByValorMovimientoIdUseCase;
    private final GetValorByIdUseCase getValorByIdUseCase;

    @Override
    public EjercicioReporte verifyEjercicio(OffsetDateTime desde, OffsetDateTime hasta) {
        var ejercicio = contabilidadUseCase.verifyEjercicio(desde, hasta);
        if (ejercicio == null) {
            return null;
        }
        return EjercicioReporte.builder()
                .ejercicioId(ejercicio.getEjercicioId())
                .fechaInicio(ejercicio.getFechaInicio())
                .fechaFinal(ejercicio.getFechaFinal())
                .bloqueado(ejercicio.getBloqueado())
                .build();
    }

    @Override
    public List<BigDecimal> saldoInicial(BigDecimal cuenta, EjercicioReporte ejercicio, OffsetDateTime desde) {
        return contabilidadUseCase.saldoInicial(cuenta, ejercicio.getFechaInicio(), desde);
    }

    @Override
    public Map<BigDecimal, SaldosCuenta> saldosPorCuenta(EjercicioReporte ejercicio, OffsetDateTime desde,
                                                         OffsetDateTime hasta) {
        var saldos = contabilidadUseCase.saldosPorCuenta(ejercicio.getFechaInicio(), desde, hasta);
        Map<BigDecimal, SaldosCuenta> resultado = new HashMap<>();
        saldos.forEach((cuenta, saldo) -> resultado.put(cuenta, new SaldosCuenta(saldo.inicialDebitos(),
                saldo.inicialCreditos(), saldo.debitos(), saldo.creditos())));
        return resultado;
    }

    @Override
    public List<EjercicioReporte> findAllEjercicios() {
        return findAllEjercicioUseCase.findAll().stream()
                .map(ejercicio -> EjercicioReporte.builder()
                        .ejercicioId(ejercicio.getEjercicioId())
                        .nombre(ejercicio.getNombre())
                        .fechaInicio(ejercicio.getFechaInicio())
                        .fechaFinal(ejercicio.getFechaFinal())
                        .bloqueado(ejercicio.getBloqueado())
                        .build())
                .toList();
    }

    @Override
    public Optional<CuentaReporte> findCuentaByNumero(BigDecimal numeroCuenta) {
        return getCuentaByNumeroCuentaUseCase.getCuentaByNumeroCuenta(numeroCuenta)
                .map(cuenta -> new CuentaReporte(cuenta.getNumeroCuenta(), cuenta.getNombre(),
                        cuenta.getIntegradora()));
    }

    @Override
    public List<CuentaReporte> findAllCuentas() {
        return getAllCuentasUseCase.getAllCuentas().stream()
                .map(cuenta -> new CuentaReporte(cuenta.getNumeroCuenta(), cuenta.getNombre(),
                        cuenta.getIntegradora()))
                .toList();
    }

    @Override
    public List<CuentaReporte> findCuentasImputables() {
        return getCuentasImputablesUseCase.getCuentasImputables().stream()
                .map(cuenta -> new CuentaReporte(cuenta.getNumeroCuenta(), cuenta.getNombre(),
                        cuenta.getIntegradora()))
                .toList();
    }

    @Override
    public List<MovimientoReporte> findMovimientosCuenta(BigDecimal numeroCuenta, OffsetDateTime desde,
                                                         OffsetDateTime hasta, Byte apertura) {
        return findMovimientosCuentaUseCase
                .findAllByNumeroCuentaAndFechaContableBetweenAndApertura(numeroCuenta, desde, hasta, apertura)
                .stream().map(movimiento -> {
                    var proveedor = movimiento.getProveedor();
                    return MovimientoReporte.builder()
                            .fechaContable(movimiento.getFechaContable())
                            .ordenContable(movimiento.getOrdenContable())
                            .comprobanteId(movimiento.getComprobanteId())
                            .concepto(movimiento.getConcepto())
                            .debita(movimiento.getDebita())
                            .importe(movimiento.getImporte())
                            .proveedorId(movimiento.getProveedorId())
                            .proveedorMovimientoId(movimiento.getProveedorMovimientoId())
                            .proveedorRazonSocial(proveedor == null ? null : proveedor.getRazonSocial())
                            .build();
                }).toList();
    }

    @Override
    public List<ComprobanteReporte> findAllComprobantes() {
        return getAllComprobantesUseCase.getAllComprobantes().stream()
                .map(comprobante -> new ComprobanteReporte(comprobante.getComprobanteId(),
                        comprobante.getDescripcion()))
                .toList();
    }

    @Override
    public Optional<ProveedorPagoReporte> findProveedorPagoByFactura(Long proveedorMovimientoIdFactura) {
        return getProveedorPagosByFacturaUseCase
                .getProveedorPagosByFactura(proveedorMovimientoIdFactura).stream()
                .findFirst()
                .map(proveedorPago -> new ProveedorPagoReporte(proveedorPago.proveedorMovimientoIdPago()));
    }

    @Override
    public Optional<ProveedorMovimientoReporte> findProveedorMovimiento(Long proveedorMovimientoId) {
        return getProveedorMovimientoByIdUseCase.getProveedorMovimientoById(proveedorMovimientoId)
                .map(proveedorMovimiento -> {
                    var comprobante = proveedorMovimiento.getComprobante();
                    return new ProveedorMovimientoReporte(proveedorMovimiento.getPrefijo(),
                            proveedorMovimiento.getNumeroComprobante(),
                            proveedorMovimiento.getNombreBeneficiario(),
                            comprobante == null ? null : comprobante.getDescripcion());
                });
    }

    @Override
    public Optional<ValorMovimientoReporte> findValorMovimientoByContable(OffsetDateTime fechaContable,
                                                                          Integer ordenContable) {
        return getValorMovimientoByContableUseCase
                .getValorMovimientoByContable(fechaContable, ordenContable)
                .map(valorMovimiento -> new ValorMovimientoReporte(valorMovimiento.valorMovimientoId(),
                        valorMovimiento.valorId(), valorMovimiento.numero(), valorMovimiento.importe()));
    }

    @Override
    public Optional<ProveedorValorReporte> findProveedorValorByValorMovimientoId(Long valorMovimientoId) {
        return getProveedorValorByValorMovimientoIdUseCase
                .getProveedorValorByValorMovimientoId(valorMovimientoId)
                .map(proveedorValor -> new ProveedorValorReporte(proveedorValor.proveedorMovimientoId()));
    }

    @Override
    public Optional<ValorReporte> findValorById(Integer valorId) {
        return getValorByIdUseCase.getValorById(valorId).map(valor -> new ValorReporte(valor.concepto()));
    }

}
