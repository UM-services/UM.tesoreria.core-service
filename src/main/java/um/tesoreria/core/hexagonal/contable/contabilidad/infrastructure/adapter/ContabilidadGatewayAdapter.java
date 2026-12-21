package um.tesoreria.core.hexagonal.contable.contabilidad.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorArticulosByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoIdsForCostAdjustmentUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByTipoTransaccionIdUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.CuentaMovimientoData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EjercicioContable;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EntregaData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EntregaDetalleData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.ProveedorArticuloData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.ProveedorMovimientoData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.SumaCuentaData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.ports.out.ContabilidadGateway;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.DeleteAllByCuentaMovimientoIdInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByNumeroCuentaAndFechaContableBetweenAndAperturaUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindByCuentaMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.SumarPorCuentaUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.UpdateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByFechaUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaDetallesByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.UpdateEntregaAsientoUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ContabilidadGatewayAdapter implements ContabilidadGateway {

    private final GetEjercicioByFechaUseCase getEjercicioByFechaUseCase;
    private final SumarPorCuentaUseCase sumarPorCuentaUseCase;
    private final FindAllByNumeroCuentaAndFechaContableBetweenAndAperturaUseCase findMovimientosCuentaUseCase;
    private final FindAllByAsientoUseCase findAllByAsientoUseCase;
    private final um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.DeleteAsientoUseCase deleteCuentaMovimientoAsientoUseCase;
    private final DeleteAllByCuentaMovimientoIdInUseCase deleteAllByCuentaMovimientoIdInUseCase;
    private final CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    private final FindByCuentaMovimientoIdUseCase findByCuentaMovimientoIdUseCase;
    private final UpdateCuentaMovimientoUseCase updateCuentaMovimientoUseCase;
    private final AsientoHeaderUseCase asientoHeaderUseCase;
    private final ReservarOrdenContableUseCase reservarOrdenContableUseCase;
    private final GetComprobanteByTipoTransaccionIdUseCase getComprobanteByTipoTransaccionIdUseCase;
    private final GetProveedorMovimientoIdsForCostAdjustmentUseCase getProveedorMovimientoIdsForCostAdjustmentUseCase;
    private final GetProveedorMovimientoByIdUseCase getProveedorMovimientoByIdUseCase;
    private final GetProveedorArticulosByProveedorMovimientoIdUseCase getProveedorArticulosByProveedorMovimientoIdUseCase;
    private final GetEntregaDetallesByProveedorMovimientoIdUseCase getEntregaDetallesByProveedorMovimientoIdUseCase;
    private final GetEntregaByIdUseCase getEntregaByIdUseCase;
    private final UpdateEntregaAsientoUseCase updateEntregaAsientoUseCase;

    @Override
    public Optional<EjercicioContable> findEjercicioByFecha(LocalDate fecha) {
        return getEjercicioByFechaUseCase.getEjercicioByFecha(fecha)
                .map(ejercicio -> EjercicioContable.builder()
                        .ejercicioId(ejercicio.getEjercicioId())
                        .fechaInicio(ejercicio.getFechaInicio())
                        .fechaFinal(ejercicio.getFechaFinal())
                        .bloqueado(ejercicio.getBloqueado())
                        .build());
    }

    @Override
    public List<SumaCuentaData> sumarPorCuenta(OffsetDateTime desde, OffsetDateTime hasta, Byte apertura) {
        return sumarPorCuentaUseCase.sumarPorCuenta(desde, hasta, apertura).stream()
                .map(suma -> new SumaCuentaData(suma.numeroCuenta(), suma.debitos(), suma.creditos()))
                .toList();
    }

    @Override
    public List<CuentaMovimientoData> findAllByNumeroCuentaAndFechaContableBetweenAndApertura(
            BigDecimal numeroCuenta, OffsetDateTime desde, OffsetDateTime hasta, Byte apertura) {
        return findMovimientosCuentaUseCase
                .findAllByNumeroCuentaAndFechaContableBetweenAndApertura(numeroCuenta, desde, hasta, apertura)
                .stream().map(movimiento -> CuentaMovimientoData.builder()
                        .cuentaMovimientoId(movimiento.getCuentaMovimientoId())
                        .fechaContable(movimiento.getFechaContable())
                        .ordenContable(movimiento.getOrdenContable())
                        .item(movimiento.getItem())
                        .numeroCuenta(movimiento.getNumeroCuenta())
                        .debita(movimiento.getDebita())
                        .comprobanteId(movimiento.getComprobanteId())
                        .concepto(movimiento.getConcepto())
                        .importe(movimiento.getImporte())
                        .proveedorId(movimiento.getProveedorId())
                        .numeroAnulado(movimiento.getNumeroAnulado())
                        .version(movimiento.getVersion())
                        .proveedorMovimientoId(movimiento.getProveedorMovimientoId())
                        .proveedorMovimientoIdOrdenPago(movimiento.getProveedorMovimientoIdOrdenPago())
                        .apertura(movimiento.getApertura())
                        .trackId(movimiento.getTrackId())
                        .build())
                .toList();
    }

    @Override
    public List<CuentaMovimientoData> findAllByAsiento(OffsetDateTime fechaContable, Integer ordenContable,
                                                       Integer itemDesde, Integer debita) {
        return findAllByAsientoUseCase.findAllByAsiento(fechaContable, ordenContable, itemDesde, debita).stream()
                .map(movimiento -> CuentaMovimientoData.builder()
                        .cuentaMovimientoId(movimiento.getCuentaMovimientoId())
                        .fechaContable(movimiento.getFechaContable())
                        .ordenContable(movimiento.getOrdenContable())
                        .item(movimiento.getItem())
                        .numeroCuenta(movimiento.getNumeroCuenta())
                        .debita(movimiento.getDebita())
                        .comprobanteId(movimiento.getComprobanteId())
                        .concepto(movimiento.getConcepto())
                        .importe(movimiento.getImporte())
                        .proveedorId(movimiento.getProveedorId())
                        .numeroAnulado(movimiento.getNumeroAnulado())
                        .version(movimiento.getVersion())
                        .proveedorMovimientoId(movimiento.getProveedorMovimientoId())
                        .proveedorMovimientoIdOrdenPago(movimiento.getProveedorMovimientoIdOrdenPago())
                        .apertura(movimiento.getApertura())
                        .trackId(movimiento.getTrackId())
                        .build())
                .toList();
    }

    @Override
    public void deleteCuentaMovimientoAsiento(OffsetDateTime fechaContable, Integer ordenContable) {
        deleteCuentaMovimientoAsientoUseCase.deleteAsiento(fechaContable, ordenContable);
    }

    @Override
    public void deleteCuentaMovimientoAsiento(OffsetDateTime fechaContable, Integer ordenContable,
                                              Integer comprobanteId) {
        deleteCuentaMovimientoAsientoUseCase.deleteAsiento(fechaContable, ordenContable, comprobanteId);
    }

    @Override
    public void deleteAllCuentaMovimientoByIdIn(List<Long> cuentaMovimientoIds) {
        deleteAllByCuentaMovimientoIdInUseCase.deleteAllByCuentaMovimientoIdIn(cuentaMovimientoIds);
    }

    @Override
    public Long createCuentaMovimiento(CuentaMovimientoData data) {
        return createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(
                data.getFechaContable(), data.getOrdenContable(), data.getItem(), data.getNumeroCuenta(),
                data.getDebita(), data.getComprobanteId(), data.getConcepto(), data.getImporte(),
                data.getProveedorId(), data.getNumeroAnulado(), data.getVersion(), data.getProveedorMovimientoId(),
                data.getProveedorMovimientoIdOrdenPago(), data.getApertura(), data.getTrackId())
                .getCuentaMovimientoId();
    }

    @Override
    public void moveCuentaMovimiento(Long cuentaMovimientoId, OffsetDateTime fechaContable, Integer ordenContable) {
        var existente = findByCuentaMovimientoIdUseCase.findByCuentaMovimientoId(cuentaMovimientoId).orElseThrow();
        existente.setFechaContable(fechaContable);
        existente.setOrdenContable(ordenContable);
        updateCuentaMovimientoUseCase.updateCuentaMovimiento(existente, cuentaMovimientoId);
    }

    @Override
    public boolean hasContra(OffsetDateTime fechaContable, Integer ordenContable) {
        return asientoHeaderUseCase.hasContra(fechaContable, ordenContable);
    }

    @Override
    public void markContra(OffsetDateTime fechaContable, Integer ordenContable, OffsetDateTime fechaContra,
                           Integer ordenContra) {
        asientoHeaderUseCase.markContra(fechaContable, ordenContable, fechaContra, ordenContra);
    }

    @Override
    public void createAsiento(OffsetDateTime fecha, Integer orden, String vinculo, Long trackId) {
        asientoHeaderUseCase.create(fecha, orden, vinculo, trackId);
    }

    @Override
    public void deleteAsiento(OffsetDateTime fecha, Integer orden) {
        asientoHeaderUseCase.delete(fecha, orden);
    }

    @Override
    public boolean existsComprobanteTipoTransaccion(Integer tipoTransaccionId) {
        return getComprobanteByTipoTransaccionIdUseCase.getComprobanteByTipoTransaccionId(tipoTransaccionId)
                .isPresent();
    }

    @Override
    public Integer reservarOrdenContable(OffsetDateTime fecha) {
        return reservarOrdenContableUseCase.reservar(fecha);
    }

    @Override
    public List<Long> findProveedorMovimientoIdsForCostAdjustment() {
        return getProveedorMovimientoIdsForCostAdjustmentUseCase.getProveedorMovimientoIdsForCostAdjustment();
    }

    @Override
    public Optional<ProveedorMovimientoData> findProveedorMovimiento(Long proveedorMovimientoId) {
        return getProveedorMovimientoByIdUseCase.getProveedorMovimientoById(proveedorMovimientoId)
                .map(proveedorMovimiento -> ProveedorMovimientoData.builder()
                        .proveedorMovimientoId(proveedorMovimiento.getProveedorMovimientoId())
                        .fechaComprobante(proveedorMovimiento.getFechaComprobante())
                        .proveedorArticulos(getProveedorArticulosByProveedorMovimientoIdUseCase
                                .getProveedorArticulos(proveedorMovimientoId).stream()
                                .map(articulo -> new ProveedorArticuloData(articulo.getProveedorArticuloId()))
                                .toList())
                        .build());
    }

    @Override
    public List<EntregaDetalleData> findEntregaDetallesByProveedorArticuloId(Long proveedorArticuloId) {
        return getEntregaDetallesByProveedorMovimientoIdUseCase
                .getEntregaDetallesByProveedorArticuloId(proveedorArticuloId).stream()
                .map(detalle -> EntregaDetalleData.builder()
                        .entregaDetalleId(detalle.getEntregaDetalleId())
                        .entregaId(detalle.getEntregaId())
                        .proveedorArticuloId(detalle.getProveedorArticuloId())
                        .build())
                .toList();
    }

    @Override
    public Optional<EntregaData> findEntrega(Long entregaId) {
        return getEntregaByIdUseCase.getEntregaById(entregaId)
                .map(entrega -> EntregaData.builder()
                        .entregaId(entrega.getEntregaId())
                        .fechaContable(entrega.getFechaContable())
                        .ordenContable(entrega.getOrdenContable())
                        .build());
    }

    @Override
    public void updateEntregaAsiento(Long entregaId, OffsetDateTime fechaContable, Integer ordenContable) {
        var entrega = getEntregaByIdUseCase.getEntregaById(entregaId).orElseThrow();
        entrega.setFechaContable(fechaContable);
        entrega.setOrdenContable(ordenContable);
        updateEntregaAsientoUseCase.updateAsiento(entrega);
    }

}
