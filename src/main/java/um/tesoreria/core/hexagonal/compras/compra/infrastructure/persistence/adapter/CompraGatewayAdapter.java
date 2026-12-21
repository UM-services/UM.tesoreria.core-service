package um.tesoreria.core.hexagonal.compras.compra.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.AsientoConflictoException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.ContableException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.EjercicioBloqueadoException;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedorByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.DeleteProveedorArticuloUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorArticuloByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorArticulosByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.ProveedorArticuloComandoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.DeleteProveedorMovimientoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientosByProveedorUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.UpdateProveedorMovimientoCanceladoUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByTipoTransaccionIdUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.GetBancariaByIdUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.CreateBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.DeleteBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.GetBancoMovimientoByValorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.GetLastBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.UpdateBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoLineaUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.DeleteAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByFechaUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.EntregaComandoUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaDetallesByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.DeleteProveedorPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.CreateProveedorValorUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.DeleteProveedorValorUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetLastProveedorValorByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByValorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.CreateValorMovimientoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.DeleteValorMovimientoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.ExistsValorMovimientoByBancoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.UpdateValorMovimientoUseCase;
import um.tesoreria.core.hexagonal.track.domain.ports.in.CreateTrackUseCase;
import um.tesoreria.core.hexagonal.track.domain.ports.in.DeleteTrackUseCase;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.in.GetPermisosEfectivosUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompraGatewayAdapter implements CompraGateway {

    private final GetProveedorByIdUseCase getProveedorByIdUseCase;
    private final GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    private final GetProveedorMovimientoByIdUseCase getProveedorMovimientoByIdUseCase;
    private final UpdateProveedorMovimientoCanceladoUseCase updateProveedorMovimientoCanceladoUseCase;
    private final DeleteProveedorMovimientoUseCase deleteProveedorMovimientoUseCase;
    private final GetProveedorMovimientosByProveedorUseCase getProveedorMovimientosByProveedorUseCase;
    private final GetProveedorPagosByProveedorMovimientoIdPagoUseCase getPagosByMovimientoPagoUseCase;
    private final DeleteProveedorPagoUseCase deleteProveedorPagoUseCase;
    private final GetProveedorValoresByProveedorMovimientoIdUseCase getProveedorValoresByMovimientoUseCase;
    private final GetProveedorValoresByValorMovimientoIdUseCase getProveedorValoresByValorMovimientoUseCase;
    private final GetLastProveedorValorByProveedorMovimientoIdUseCase getLastProveedorValorUseCase;
    private final CreateProveedorValorUseCase createProveedorValorUseCase;
    private final DeleteProveedorValorUseCase deleteProveedorValorUseCase;
    private final GetValorMovimientoByIdUseCase getValorMovimientoByIdUseCase;
    private final CreateValorMovimientoUseCase createValorMovimientoUseCase;
    private final UpdateValorMovimientoUseCase updateValorMovimientoUseCase;
    private final DeleteValorMovimientoUseCase deleteValorMovimientoUseCase;
    private final GetValorMovimientosByOrdenPagoUseCase getValorMovimientosByOrdenPagoUseCase;
    private final GetBancoMovimientoByValorMovimientoIdUseCase getBancoMovimientoByValorMovimientoIdUseCase;
    private final CreateBancoMovimientoUseCase createBancoMovimientoUseCase;
    private final UpdateBancoMovimientoUseCase updateBancoMovimientoUseCase;
    private final DeleteBancoMovimientoUseCase deleteBancoMovimientoUseCase;
    private final GetLastBancoMovimientoUseCase getLastBancoMovimientoUseCase;
    private final GetProveedorArticulosByProveedorMovimientoIdUseCase getProveedorArticulosUseCase;
    private final GetProveedorArticuloByIdUseCase getProveedorArticuloByIdUseCase;
    private final ProveedorArticuloComandoUseCase proveedorArticuloComandoUseCase;
    private final DeleteProveedorArticuloUseCase deleteProveedorArticuloUseCase;
    private final GetEntregaByIdUseCase getEntregaByIdUseCase;
    private final GetEntregaDetallesByProveedorMovimientoIdUseCase getEntregaDetallesUseCase;
    private final EntregaComandoUseCase entregaComandoUseCase;
    private final CreateTrackUseCase createTrackUseCase;
    private final DeleteTrackUseCase deleteTrackUseCase;
    private final ReservarOrdenContableUseCase reservarOrdenContableUseCase;
    private final AsientoHeaderUseCase asientoHeaderUseCase;
    private final DeleteAsientoUseCase deleteAsientoUseCase;
    private final GetEjercicioByFechaUseCase getEjercicioByFechaUseCase;
    private final GetComprobanteByTipoTransaccionIdUseCase getComprobanteByTipoTransaccionIdUseCase;
    private final FindAllByAsientoUseCase findAllByAsientoUseCase;
    private final CreateCuentaMovimientoLineaUseCase createCuentaMovimientoLineaUseCase;
    private final GetValorByIdUseCase getValorByIdUseCase;
    private final GetBancariaByIdUseCase getBancariaByIdUseCase;
    private final GetPermisosEfectivosUseCase getPermisosEfectivosUseCase;
    private final ExistsValorMovimientoByBancoUseCase existsValorMovimientoByBancoUseCase;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public boolean hasPermission(Long userId, String clave) {
        if (userId == null) {
            return false;
        }
        try {
            var efectivo = getPermisosEfectivosUseCase.getPermisosEfectivos(userId);
            return efectivo.getPermisos() != null && efectivo.getPermisos().contains(clave);
        } catch (RuntimeException e) {
            return false;
        }
    }

    @Override
    public Optional<ComprobanteData> findComprobante(Integer comprobanteId) {
        return getComprobanteByIdUseCase.getComprobanteById(comprobanteId)
                .map(c -> new ComprobanteData(c.getComprobanteId(), c.getDescripcion(),
                        c.getOrdenPago(), c.getDebita()));
    }

    @Override
    public Optional<ProveedorData> findProveedor(Integer proveedorId) {
        return getProveedorByIdUseCase.getProveedorById(proveedorId)
                .map(p -> new ProveedorData(p.getProveedorId(), p.getRazonSocial(), p.getCuit(),
                        p.getNumeroCuenta(), p.getOrdenCheque()));
    }

    @Override
    public Optional<MovimientoData> findMovimiento(Long proveedorMovimientoId) {
        return getProveedorMovimientoByIdUseCase.getProveedorMovimientoById(proveedorMovimientoId)
                .map(pm -> {
                    ComprobanteData comprobante = pm.getComprobante() == null ? null
                            : new ComprobanteData(pm.getComprobante().getComprobanteId(),
                            pm.getComprobante().getDescripcion(), pm.getComprobante().getOrdenPago(),
                            pm.getComprobante().getDebita());
                    ProveedorData proveedor = pm.getProveedor() == null ? null
                            : new ProveedorData(pm.getProveedor().getProveedorId(),
                            pm.getProveedor().getRazonSocial(), pm.getProveedor().getCuit(),
                            pm.getProveedor().getNumeroCuenta(), pm.getProveedor().getOrdenCheque());
                    return new MovimientoData(pm.getProveedorMovimientoId(), pm.getProveedorId(),
                            pm.getNombreBeneficiario(), pm.getPrefijo(), pm.getNumeroComprobante(),
                            pm.getImporte(), pm.getCancelado(), pm.getFechaComprobante(),
                            pm.getFechaContable(), pm.getOrdenContable(), pm.getFechaAnulacion(),
                            comprobante, proveedor);
                });
    }

    @Override
    public void updateMovimientoCancelado(Long proveedorMovimientoId, BigDecimal cancelado) {
        updateProveedorMovimientoCanceladoUseCase.updateCancelado(proveedorMovimientoId, cancelado);
    }

    @Override
    public void updateMovimientoFechaAnulacion(Long proveedorMovimientoId, OffsetDateTime fechaAnulacion) {
        updateProveedorMovimientoCanceladoUseCase.updateFechaAnulacion(proveedorMovimientoId, fechaAnulacion);
    }

    @Override
    public void deleteMovimiento(Long proveedorMovimientoId) {
        deleteProveedorMovimientoUseCase.deleteProveedorMovimiento(proveedorMovimientoId);
    }

    @Override
    public List<MovimientoData> findMovimientosByProveedor(Integer proveedorId, Integer geograficaId) {
        return getProveedorMovimientosByProveedorUseCase
                .getProveedorMovimientosByProveedor(proveedorId, geograficaId).stream()
                .map(pm -> {
                    ComprobanteData comprobante = pm.getComprobante() == null ? null
                            : new ComprobanteData(pm.getComprobante().getComprobanteId(),
                            pm.getComprobante().getDescripcion(), pm.getComprobante().getOrdenPago(),
                            pm.getComprobante().getDebita());
                    ProveedorData proveedor = pm.getProveedor() == null ? null
                            : new ProveedorData(pm.getProveedor().getProveedorId(),
                            pm.getProveedor().getRazonSocial(), pm.getProveedor().getCuit(),
                            pm.getProveedor().getNumeroCuenta(), pm.getProveedor().getOrdenCheque());
                    return new MovimientoData(pm.getProveedorMovimientoId(), pm.getProveedorId(),
                            pm.getNombreBeneficiario(), pm.getPrefijo(), pm.getNumeroComprobante(),
                            pm.getImporte(), pm.getCancelado(), pm.getFechaComprobante(),
                            pm.getFechaContable(), pm.getOrdenContable(), pm.getFechaAnulacion(),
                            comprobante, proveedor);
                }).toList();
    }

    @Override
    public List<PagoData> findPagosByMovimientoPago(Long proveedorMovimientoIdPago) {
        return getPagosByMovimientoPagoUseCase.getProveedorPagos(proveedorMovimientoIdPago).stream()
                .map(p -> new PagoData(p.proveedorPagoId(), p.proveedorMovimientoIdFactura(),
                        p.importeAplicado()))
                .toList();
    }

    @Override
    public void deletePagosByIds(List<Long> proveedorPagoIds) {
        deleteProveedorPagoUseCase.deleteAllByProveedorPagoIdIn(proveedorPagoIds);
    }

    @Override
    public List<ProveedorValorData> findProveedorValoresByMovimiento(Long proveedorMovimientoId) {
        return getProveedorValoresByMovimientoUseCase.getProveedorValores(proveedorMovimientoId).stream()
                .map(pv -> new ProveedorValorData(pv.proveedorValorId(), pv.proveedorMovimientoId(),
                        pv.orden(), pv.valorMovimientoId()))
                .toList();
    }

    @Override
    public List<ProveedorValorData> findProveedorValoresByValorMovimiento(Long valorMovimientoId) {
        return getProveedorValoresByValorMovimientoUseCase
                .getProveedorValoresByValorMovimientoId(valorMovimientoId).stream()
                .map(pv -> new ProveedorValorData(pv.proveedorValorId(), pv.proveedorMovimientoId(),
                        pv.orden(), pv.valorMovimientoId()))
                .toList();
    }

    @Override
    public Optional<ProveedorValorData> findLastProveedorValorByMovimiento(Long proveedorMovimientoId) {
        return getLastProveedorValorUseCase
                .getLastProveedorValorByProveedorMovimientoId(proveedorMovimientoId)
                .map(pv -> new ProveedorValorData(pv.proveedorValorId(), pv.proveedorMovimientoId(),
                        pv.orden(), pv.valorMovimientoId()));
    }

    @Override
    public ProveedorValorData createProveedorValor(Long proveedorMovimientoId, Integer orden,
                                                   Long valorMovimientoId) {
        var saved = createProveedorValorUseCase
                .createProveedorValor(proveedorMovimientoId, orden, valorMovimientoId);
        return new ProveedorValorData(saved.proveedorValorId(), saved.proveedorMovimientoId(),
                saved.orden(), saved.valorMovimientoId());
    }

    @Override
    public void deleteProveedorValor(Long proveedorValorId) {
        deleteProveedorValorUseCase.deleteByProveedorValorId(proveedorValorId);
    }

    @Override
    public void deleteProveedorValoresByIds(List<Long> proveedorValorIds) {
        deleteProveedorValorUseCase.deleteAllByProveedorValorIdIn(proveedorValorIds);
    }

    @Override
    public Optional<ValorMovimientoData> findValorMovimiento(Long valorMovimientoId) {
        return getValorMovimientoByIdUseCase.getValorMovimientoById(valorMovimientoId)
                .map(vm -> new ValorMovimientoData(vm.valorMovimientoId(), vm.valorId(),
                        vm.fechaEmision(), vm.numero(), vm.bancariaIdOrigen(), vm.fechaEfectivizacion(),
                        vm.importe(), vm.estado(), vm.nombreTitular(), vm.cuitTitular(),
                        vm.reemplazo(), vm.fechaContable(), vm.ordenContable(), vm.letras(),
                        vm.fechaContableAnulacion(), vm.ordenContableAnulacion()));
    }

    @Override
    public ValorMovimientoData createValorMovimiento(ValorMovimientoData vm) {
        var saved = createValorMovimientoUseCase.createValorMovimiento(
                new CreateValorMovimientoUseCase.ValorMovimientoRequest(
                        vm.valorId(), vm.fechaEmision(), vm.numero(), vm.bancariaIdOrigen(),
                        vm.fechaEfectivizacion(), vm.importe(), vm.estado(), vm.nombreTitular(),
                        vm.cuitTitular(), vm.reemplazo(), vm.fechaContable(), vm.ordenContable(),
                        vm.letras(), vm.fechaContableAnulacion(), vm.ordenContableAnulacion()));
        return new ValorMovimientoData(saved.valorMovimientoId(), saved.valorId(), saved.fechaEmision(),
                saved.numero(), saved.bancariaIdOrigen(), saved.fechaEfectivizacion(), saved.importe(),
                saved.estado(), saved.nombreTitular(), saved.cuitTitular(), saved.reemplazo(),
                saved.fechaContable(), saved.ordenContable(), saved.letras(),
                saved.fechaContableAnulacion(), saved.ordenContableAnulacion());
    }

    @Override
    public void updateValorMovimiento(Long valorMovimientoId, ValorMovimientoData vm) {
        updateValorMovimientoUseCase.updateValorMovimiento(valorMovimientoId,
                new CreateValorMovimientoUseCase.ValorMovimientoRequest(
                        vm.valorId(), vm.fechaEmision(), vm.numero(), vm.bancariaIdOrigen(),
                        vm.fechaEfectivizacion(), vm.importe(), vm.estado(), vm.nombreTitular(),
                        vm.cuitTitular(), vm.reemplazo(), vm.fechaContable(), vm.ordenContable(),
                        vm.letras(), vm.fechaContableAnulacion(), vm.ordenContableAnulacion()));
    }

    @Override
    public void deleteValorMovimiento(Long valorMovimientoId) {
        deleteValorMovimientoUseCase.deleteByValorMovimientoId(valorMovimientoId);
    }

    @Override
    public void deleteValorMovimientosByIds(List<Long> valorMovimientoIds) {
        deleteValorMovimientoUseCase.deleteAllByValorMovimientoIdIn(valorMovimientoIds);
    }

    @Override
    public List<ValorMovimientoData> findValorMovimientosByOrdenPago(Long proveedorMovimientoId) {
        return getValorMovimientosByOrdenPagoUseCase.getValorMovimientosByOrdenPago(proveedorMovimientoId)
                .stream()
                .map(vm -> new ValorMovimientoData(vm.valorMovimientoId(), vm.valorId(),
                        vm.fechaEmision(), vm.numero(), vm.bancariaIdOrigen(), vm.fechaEfectivizacion(),
                        vm.importe(), vm.estado(), vm.nombreTitular(), vm.cuitTitular(),
                        vm.reemplazo(), vm.fechaContable(), vm.ordenContable(), vm.letras(),
                        vm.fechaContableAnulacion(), vm.ordenContableAnulacion()))
                .toList();
    }

    @Override
    public Optional<BancoMovimientoData> findBancoMovimientoByValorMovimiento(Long valorMovimientoId) {
        return getBancoMovimientoByValorMovimientoIdUseCase
                .getBancoMovimientoByValorMovimientoId(valorMovimientoId)
                .map(bm -> new BancoMovimientoData(bm.bancoMovimientoId(), bm.bancariaId(), bm.fecha(),
                        bm.orden(), bm.tipo(), bm.numeroComprobante(), bm.concepto(), bm.importe(),
                        bm.numeroCuenta(), bm.debita(), bm.fechaConciliacion(), bm.anulado(),
                        bm.fechaContable(), bm.ordenContable(), bm.valorMovimientoId()));
    }

    @Override
    public Long createBancoMovimiento(BancoMovimientoData bm) {
        var saved = createBancoMovimientoUseCase.createBancoMovimiento(
                new CreateBancoMovimientoUseCase.BancoMovimientoRequest(
                        bm.bancariaId(), bm.fecha(), bm.orden(), bm.tipo(), bm.numeroComprobante(),
                        bm.concepto(), bm.importe(), bm.numeroCuenta(), bm.debita(),
                        bm.fechaConciliacion(), bm.anulado(), bm.fechaContable(),
                        bm.ordenContable(), bm.valorMovimientoId()));
        return saved.bancoMovimientoId();
    }

    @Override
    public void updateBancoMovimiento(Long bancoMovimientoId, BancoMovimientoData bm) {
        updateBancoMovimientoUseCase.updateBancoMovimiento(bancoMovimientoId,
                new CreateBancoMovimientoUseCase.BancoMovimientoRequest(
                        bm.bancariaId(), bm.fecha(), bm.orden(), bm.tipo(), bm.numeroComprobante(),
                        bm.concepto(), bm.importe(), bm.numeroCuenta(), bm.debita(),
                        bm.fechaConciliacion(), bm.anulado(), bm.fechaContable(),
                        bm.ordenContable(), bm.valorMovimientoId()));
    }

    @Override
    public void deleteBancoMovimiento(Long bancoMovimientoId) {
        deleteBancoMovimientoUseCase.deleteByBancoMovimientoId(bancoMovimientoId);
    }

    @Override
    public void deleteBancoMovimientosByIds(List<Long> bancoMovimientoIds) {
        deleteBancoMovimientoUseCase.deleteAllByBancoMovimientoIdIn(bancoMovimientoIds);
    }

    @Override
    public Long nextBancoMovimientoOrden(Long bancariaId, OffsetDateTime fecha) {
        return getLastBancoMovimientoUseCase.getLastBancoMovimiento(bancariaId, fecha)
                .map(bm -> bm.orden() + 1L).orElse(1L);
    }

    @Override
    public List<ProveedorArticuloData> findProveedorArticulos(Long proveedorMovimientoId, boolean asignables) {
        return getProveedorArticulosUseCase
                .getProveedorArticulosByProveedorMovimientoId(proveedorMovimientoId, asignables)
                .stream()
                .map(pa -> new ProveedorArticuloData(pa.getProveedorArticuloId(),
                        pa.getProveedorMovimientoId(), pa.getOrden(), pa.getArticuloId(),
                        pa.getConcepto(), pa.getCantidad(), pa.getEntregado(), pa.getAsignado(),
                        pa.getArticuloDirecto()))
                .toList();
    }

    @Override
    public Optional<ProveedorArticuloData> findProveedorArticulo(Long proveedorArticuloId) {
        try {
            var pa = getProveedorArticuloByIdUseCase.getById(proveedorArticuloId);
            return Optional.of(new ProveedorArticuloData(pa.getProveedorArticuloId(),
                    pa.getProveedorMovimientoId(), pa.getOrden(), pa.getArticuloId(),
                    pa.getConcepto(), pa.getCantidad(), pa.getEntregado(), pa.getAsignado(),
                    pa.getArticuloDirecto()));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public void updateProveedorArticulo(Long proveedorArticuloId, BigDecimal asignado, BigDecimal entregado) {
        proveedorArticuloComandoUseCase.updateAsignadoYEntregado(proveedorArticuloId, asignado, entregado);
    }

    @Override
    public void deleteProveedorArticulosByIds(List<Long> proveedorArticuloIds) {
        deleteProveedorArticuloUseCase.deleteAllByIdIn(proveedorArticuloIds);
    }

    @Override
    public void createProveedorArticuloTrack(Long proveedorMovimientoId, Long proveedorArticuloId,
                                             Long trackId, BigDecimal importe) {
        proveedorArticuloComandoUseCase.createProveedorArticuloTrack(proveedorMovimientoId,
                proveedorArticuloId, trackId, importe);
    }

    @Override
    public void deleteProveedorArticuloTracksByIds(List<Long> proveedorArticuloIds) {
        proveedorArticuloComandoUseCase
                .deleteProveedorArticuloTracksByProveedorArticuloIdIn(proveedorArticuloIds);
    }

    @Override
    public void deleteProveedorArticuloTrackByArticuloAndTrack(Long proveedorArticuloId, Long trackId) {
        proveedorArticuloComandoUseCase
                .deleteProveedorArticuloTrackByProveedorArticuloIdAndTrackId(proveedorArticuloId, trackId);
    }

    @Override
    public Optional<EntregaData> findEntrega(Long entregaId) {
        return getEntregaByIdUseCase.getEntregaById(entregaId)
                .map(e -> new EntregaData(e.entregaId(), e.fechaContable(), e.ordenContable(), e.trackId()));
    }

    @Override
    public Long createEntrega(OffsetDateTime fecha, Integer ubicacionId, OffsetDateTime fechaContable,
                              Integer ordenContable, String tipo, Long trackId) {
        return entregaComandoUseCase.createEntrega(fecha, ubicacionId, fechaContable, ordenContable,
                tipo, trackId);
    }

    @Override
    public void deleteEntrega(Long entregaId) {
        entregaComandoUseCase.deleteEntrega(entregaId);
    }

    @Override
    public List<EntregaDetalleData> findEntregaDetallesByEntrega(Long entregaId) {
        return getEntregaDetallesUseCase.getEntregaDetallesByEntregaId(entregaId).stream()
                .map(d -> new EntregaDetalleData(d.entregaDetalleId(), d.entregaId(),
                        d.proveedorMovimientoId(), d.orden(), d.cantidad(), d.trackId(),
                        d.proveedorArticuloId()))
                .toList();
    }

    @Override
    public List<EntregaDetalleData> findEntregaDetallesByMovimiento(Long proveedorMovimientoId) {
        return getEntregaDetallesUseCase
                .getEntregaDetallesByProveedorMovimientoId(proveedorMovimientoId)
                .stream()
                .map(d -> new EntregaDetalleData(d.entregaDetalleId(), d.entregaId(),
                        d.proveedorMovimientoId(), d.orden(), d.cantidad(), d.trackId(),
                        d.proveedorArticuloId()))
                .toList();
    }

    @Override
    public List<EntregaDetalleData> findEntregaDetallesByMovimientoAndOrden(Long proveedorMovimientoId,
                                                                            Integer orden) {
        return getEntregaDetallesUseCase
                .getEntregaDetallesByProveedorMovimientoIdAndOrden(proveedorMovimientoId, orden)
                .stream()
                .map(d -> new EntregaDetalleData(d.entregaDetalleId(), d.entregaId(),
                        d.proveedorMovimientoId(), d.orden(), d.cantidad(), d.trackId(),
                        d.proveedorArticuloId()))
                .toList();
    }

    @Override
    public Long createEntregaDetalle(Long entregaId, Long articuloId, Long proveedorMovimientoId,
                                     Integer orden, String concepto, BigDecimal cantidad, Long trackId) {
        return entregaComandoUseCase.createEntregaDetalle(entregaId, articuloId, proveedorMovimientoId,
                orden, concepto, cantidad, trackId);
    }

    @Override
    public void deleteEntregaDetalle(Long entregaDetalleId) {
        entregaComandoUseCase.deleteEntregaDetalle(entregaDetalleId);
    }

    @Override
    public Long createTrack(String descripcion) {
        var track = createTrackUseCase.createTrack(descripcion);
        return track.getTrackId();
    }

    @Override
    public void deleteTrack(Long trackId) {
        deleteTrackUseCase.deleteTrack(trackId);
    }

    @Override
    public AsientoData nextAsiento(OffsetDateTime fecha) {
        return new AsientoData(fecha, reservarOrdenContableUseCase.reservar(fecha));
    }

    @Override
    public int ejercicioBloqueado(OffsetDateTime fecha) {
        var ejercicio = getEjercicioByFechaUseCase.getEjercicioByFecha(fecha.toLocalDate()).orElse(null);
        return ejercicio == null ? 1 : ejercicio.getBloqueado();
    }

    @Override
    public void flush() {
        entityManager.flush();
    }

    @Override
    public boolean deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable) {
        if (!ejercicioAbierto(fechaContable)) {
            return false;
        }
        try {
            deleteAsientoUseCase.deleteAsiento(fechaContable, ordenContable);
        } catch (RuntimeException e) {
            if ("AsientoConflictoException".equals(e.getClass().getSimpleName())) {
                throw new AsientoConflictoException(e.getMessage());
            }
            throw e;
        }
        asientoHeaderUseCase.delete(fechaContable, ordenContable);
        return true;
    }

    @Override
    public boolean deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable, Integer comprobanteId) {
        if (!ejercicioAbierto(fechaContable)) {
            return false;
        }
        try {
            deleteAsientoUseCase.deleteAsiento(fechaContable, ordenContable, comprobanteId);
        } catch (RuntimeException e) {
            if ("AsientoConflictoException".equals(e.getClass().getSimpleName())) {
                throw new AsientoConflictoException(e.getMessage());
            }
            throw e;
        }
        asientoHeaderUseCase.delete(fechaContable, ordenContable);
        return true;
    }

    @Override
    public void saveAsiento(OffsetDateTime fechaContable, Integer ordenContable,
                            Long proveedorMovimientoId, String vinculo, List<LineaAsiento> lineas) {
        if (!ejercicioAbierto(fechaContable)) {
            throw new EjercicioBloqueadoException();
        }
        asientoHeaderUseCase.create(fechaContable, ordenContable, vinculo, null);
        int item = 0;
        for (LineaAsiento linea : lineas) {
            createCuentaMovimientoLinea(linea, fechaContable, ordenContable, ++item,
                    proveedorMovimientoId != null ? proveedorMovimientoId : linea.proveedorMovimientoId());
        }
    }

    @Override
    public void createAsientoHeader(OffsetDateTime fechaContable, Integer ordenContable, String vinculo,
                                    Long trackId) {
        asientoHeaderUseCase.create(fechaContable, ordenContable, vinculo, trackId);
    }

    @Override
    public Long createCuentaMovimiento(OffsetDateTime fechaContable, Integer ordenContable,
                                       LineaAsiento linea) {
        return createCuentaMovimientoLineaUseCase.createLinea(
                new CreateCuentaMovimientoLineaUseCase.Linea(
                        fechaContable,
                        ordenContable,
                        null,
                        linea.numeroCuenta(),
                        linea.debita(),
                        linea.comprobanteId(),
                        linea.concepto(),
                        linea.importe(),
                        linea.proveedorId(),
                        linea.proveedorMovimientoId(),
                        linea.trackId()));
    }

    private Long createCuentaMovimientoLinea(LineaAsiento linea, OffsetDateTime fechaContable,
                                             Integer ordenContable, Integer item,
                                             Long proveedorMovimientoId) {
        return createCuentaMovimientoLineaUseCase.createLinea(
                new CreateCuentaMovimientoLineaUseCase.Linea(
                        fechaContable,
                        ordenContable,
                        item,
                        linea.numeroCuenta(),
                        linea.debita(),
                        linea.comprobanteId(),
                        linea.concepto(),
                        linea.importe(),
                        linea.proveedorId(),
                        proveedorMovimientoId,
                        linea.trackId()));
    }

    @Override
    public AsientoData contraAsiento(OffsetDateTime fechaContable, Integer ordenContable,
                                     OffsetDateTime fechaAnulacion) {
        if (asientoHeaderUseCase.hasContra(fechaContable, ordenContable)) {
            throw new ContableException(fechaContable, ordenContable);
        }
        var comprobante = getComprobanteByTipoTransaccionIdUseCase.getComprobanteByTipoTransaccionId(99)
                .orElse(null);
        if (comprobante == null) {
            throw new ContableException(fechaContable, ordenContable);
        }
        var lineas = findAllByAsientoUseCase.findAllByAsiento(fechaContable, ordenContable, 0, 2);
        Integer nuevoOrden = reservarOrdenContableUseCase.reservar(fechaAnulacion);
        asientoHeaderUseCase.markContra(fechaContable, ordenContable, fechaAnulacion, nuevoOrden);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String vinculo = "Contraasiento de ASIENTO "
                + fechaContable.format(formatter) + " - " + ordenContable;
        asientoHeaderUseCase.create(fechaAnulacion, nuevoOrden, vinculo, null);
        Integer comprobanteId = comprobante.getComprobanteId();
        for (var linea : lineas) {
            createCuentaMovimientoLineaUseCase.createLinea(new CreateCuentaMovimientoLineaUseCase.Linea(
                    fechaAnulacion,
                    nuevoOrden,
                    linea.getItem(),
                    linea.getNumeroCuenta(),
                    (byte) (1 - linea.getDebita()),
                    comprobanteId,
                    linea.getConcepto(),
                    linea.getImporte(),
                    linea.getProveedorId(),
                    linea.getProveedorMovimientoId(),
                    linea.getTrackId()));
        }
        return new AsientoData(fechaAnulacion, nuevoOrden);
    }

    private boolean ejercicioAbierto(OffsetDateTime fecha) {
        var ejercicio = getEjercicioByFechaUseCase.getEjercicioByFecha(fecha.toLocalDate()).orElse(null);
        return ejercicio != null && ejercicio.getBloqueado() == 0;
    }

    @Override
    public Optional<ValorData> findValor(Integer valorId) {
        return getValorByIdUseCase.getValorById(valorId)
                .map(v -> new ValorData(v.valorId(), v.concepto(), v.categoria(), v.numeroCuenta()));
    }

    @Override
    public boolean existsValorMovimientoByBanco(Integer valorId, Long numero, Long bancariaIdOrigen) {
        return existsValorMovimientoByBancoUseCase.existsByBanco(valorId, numero, bancariaIdOrigen);
    }

    @Override
    public BigDecimal findBancariaNumeroCuenta(Long bancariaId) {
        return getBancariaByIdUseCase.getBancariaById(bancariaId).getNumeroCuenta();
    }
}
