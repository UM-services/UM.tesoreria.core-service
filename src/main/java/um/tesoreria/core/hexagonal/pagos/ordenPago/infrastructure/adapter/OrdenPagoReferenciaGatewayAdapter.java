package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetArticuloByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedorByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.UpdateProveedorUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorArticulosByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.CreateProveedorMovimientoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetLastProveedorMovimientoByComprobanteUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetLastProveedorMovimientoByOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientosByIdsUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.LockProveedorMovimientosByIdsUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.UpdateProveedorMovimientoCanceladoUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.GetBancariaByIdUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByFechaUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaAsignacionesByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.*;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoReferenciaGateway;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdFacturaUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.in.GetUbicacionArticuloUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OrdenPagoReferenciaGatewayAdapter implements OrdenPagoReferenciaGateway {

    private final GetProveedorByIdUseCase getProveedorByIdUseCase;
    private final UpdateProveedorUseCase updateProveedorUseCase;
    private final GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    private final GetEjercicioByFechaUseCase getEjercicioByFechaUseCase;
    private final GetValorByIdUseCase getValorByIdUseCase;
    private final GetBancariaByIdUseCase getBancariaByIdUseCase;
    private final GetArticuloByIdUseCase getArticuloByIdUseCase;
    private final GetProveedorArticulosByProveedorMovimientoIdUseCase getProveedorArticulosUseCase;
    private final GetUbicacionArticuloUseCase getUbicacionArticuloUseCase;
    private final GetEntregaAsignacionesByProveedorMovimientoIdUseCase getEntregaAsignacionesUseCase;
    private final GetProveedorMovimientoByIdUseCase getProveedorMovimientoByIdUseCase;
    private final GetProveedorMovimientosByIdsUseCase getProveedorMovimientosByIdsUseCase;
    private final LockProveedorMovimientosByIdsUseCase lockProveedorMovimientosByIdsUseCase;
    private final CreateProveedorMovimientoUseCase createProveedorMovimientoUseCase;
    private final UpdateProveedorMovimientoCanceladoUseCase updateProveedorMovimientoCanceladoUseCase;
    private final GetProveedorMovimientoByOrdenPagoUseCase getProveedorMovimientoByOrdenPagoUseCase;
    private final GetLastProveedorMovimientoByOrdenPagoUseCase getLastProveedorMovimientoByOrdenPagoUseCase;
    private final GetLastProveedorMovimientoByComprobanteUseCase getLastProveedorMovimientoByComprobanteUseCase;
    private final GetProveedorPagosByProveedorMovimientoIdFacturaUseCase getProveedorPagosByFacturaUseCase;
    private final GetProveedorPagosByProveedorMovimientoIdPagoUseCase getProveedorPagosByPagoUseCase;
    private final GetProveedorValoresByProveedorMovimientoIdUseCase getProveedorValoresUseCase;
    private final GetValorMovimientosByIdInUseCase getValorMovimientosByIdInUseCase;

    @Override
    public Optional<OrdenPagoProveedor> findProveedorById(Integer proveedorId) {
        return getProveedorByIdUseCase.getProveedorById(proveedorId)
                .map(p -> OrdenPagoProveedor.builder()
                        .proveedorId(p.getProveedorId())
                        .cuit(p.getCuit())
                        .nombreFantasia(p.getNombreFantasia())
                        .razonSocial(p.getRazonSocial())
                        .ordenCheque(p.getOrdenCheque())
                        .domicilio(p.getDomicilio())
                        .telefono(p.getTelefono())
                        .fax(p.getFax())
                        .celular(p.getCelular())
                        .email(p.getEmail())
                        .emailInterno(p.getEmailInterno())
                        .numeroCuenta(p.getNumeroCuenta())
                        .habilitado(p.getHabilitado())
                        .cbu(p.getCbu())
                        .build());
    }

    @Override
    public void updateProveedorEmails(Integer proveedorId, String email, String emailInterno) {
        updateProveedorUseCase.updateEmails(proveedorId, email, emailInterno);
    }

    @Override
    public OrdenPagoComprobante getComprobanteById(Integer comprobanteId) {
        return getComprobanteByIdUseCase.getComprobanteById(comprobanteId)
                .map(c -> OrdenPagoComprobante.builder()
                        .comprobanteId(c.getComprobanteId())
                        .descripcion(c.getDescripcion())
                        .tipoTransaccionId(c.getTipoTransaccionId())
                        .ordenPago(c.getOrdenPago())
                        .aplicaPendiente(c.getAplicaPendiente())
                        .cuentaCorriente(c.getCuentaCorriente())
                        .debita(c.getDebita())
                        .diasVigencia(c.getDiasVigencia())
                        .facturacionElectronica(c.getFacturacionElectronica())
                        .comprobanteAfipId(c.getComprobanteAfipId())
                        .puntoVenta(c.getPuntoVenta())
                        .letraComprobante(c.getLetraComprobante())
                        .build())
                .orElseThrow(() -> new OrdenPagoException("Cannot find Comprobante " + comprobanteId));
    }

    @Override
    public Optional<OrdenPagoEjercicio> findEjercicioByFecha(LocalDate fecha) {
        return getEjercicioByFechaUseCase.getEjercicioByFecha(fecha)
                .map(e -> new OrdenPagoEjercicio(e.getEjercicioId(), e.getBloqueado()));
    }

    @Override
    public Optional<OrdenPagoTipoValor> findValorById(Integer valorId) {
        return getValorByIdUseCase.getValorById(valorId)
                .map(v -> new OrdenPagoTipoValor(v.valorId(), v.concepto(), v.categoria(), v.numeroCuenta()));
    }

    @Override
    public OrdenPagoTipoValor getValorById(Integer valorId) {
        return findValorById(valorId)
                .orElseThrow(() -> new OrdenPagoException("Cannot find Valor " + valorId));
    }

    @Override
    public OrdenPagoBancaria getBancariaById(Long bancariaId) {
        var b = getBancariaByIdUseCase.getBancariaById(bancariaId);
        return new OrdenPagoBancaria(b.getBancariaId(), b.getBanco(), b.getNumero(), b.getNumeroCuenta());
    }

    @Override
    public Optional<OrdenPagoArticulo> findArticuloById(Long articuloId) {
        return getArticuloByIdUseCase.getArticuloById(articuloId)
                .map(a -> new OrdenPagoArticulo(a.getArticuloId(), a.getNombre(), a.getNumeroCuenta()));
    }

    @Override
    public List<OrdenPagoProveedorArticulo> findArticulosByProveedorMovimientoId(Long proveedorMovimientoId) {
        return getProveedorArticulosUseCase
                .getProveedorArticulosByProveedorMovimientoId(proveedorMovimientoId, false).stream()
                .map(a -> new OrdenPagoProveedorArticulo(a.getProveedorArticuloId(), a.getProveedorMovimientoId(),
                        a.getArticuloId(), a.getPrecioFinal()))
                .toList();
    }

    @Override
    public Optional<OrdenPagoUbicacionArticulo> findUbicacionArticulo(Integer ubicacionId, Long articuloId) {
        return getUbicacionArticuloUseCase.getByUbicacionAndArticulo(ubicacionId, articuloId)
                .map(u -> new OrdenPagoUbicacionArticulo(u.getNumeroCuenta(),
                        u.getUbicacion() != null ? u.getUbicacion().getNombre() : ""));
    }

    @Override
    public List<OrdenPagoEntregaAsignacion> findAsignacionesByProveedorMovimientoIds(List<Long> proveedorMovimientoIds) {
        return getEntregaAsignacionesUseCase.getEntregaAsignaciones(proveedorMovimientoIds).stream()
                .map(a -> new OrdenPagoEntregaAsignacion(
                        new OrdenPagoEntrega(a.entrega().entregaId(), a.entrega().fecha(),
                                a.entrega().ubicacionId(), a.entrega().recibe(), a.entrega().observacion(),
                                a.entrega().fechaContable(), a.entrega().ordenContable(), a.entrega().anulada(),
                                a.entrega().tipo(), a.entrega().trackId()),
                        new OrdenPagoEntregaDetalle(a.detalle().entregaDetalleId(), a.detalle().entregaId(),
                                a.detalle().articuloId(), a.detalle().proveedorMovimientoId(),
                                a.detalle().cantidad())))
                .toList();
    }

    @Override
    public OrdenPagoMovimiento getMovimientoById(Long proveedorMovimientoId) {
        return getProveedorMovimientoByIdUseCase.getProveedorMovimientoById(proveedorMovimientoId)
                .map(pm -> OrdenPagoMovimiento.builder()
                        .proveedorMovimientoId(pm.getProveedorMovimientoId())
                        .proveedorId(pm.getProveedorId())
                        .nombreBeneficiario(pm.getNombreBeneficiario())
                        .comprobanteId(pm.getComprobanteId())
                        .fechaComprobante(pm.getFechaComprobante())
                        .fechaVencimiento(pm.getFechaVencimiento())
                        .prefijo(pm.getPrefijo())
                        .numeroComprobante(pm.getNumeroComprobante())
                        .netoSinDescuento(pm.getNetoSinDescuento())
                        .descuento(pm.getDescuento())
                        .neto(pm.getNeto())
                        .importe(pm.getImporte())
                        .cancelado(pm.getCancelado())
                        .fechaContable(pm.getFechaContable())
                        .ordenContable(pm.getOrdenContable())
                        .concepto(pm.getConcepto())
                        .fechaAnulacion(pm.getFechaAnulacion())
                        .conCargo(pm.getConCargo())
                        .solicitaFactura(pm.getSolicitaFactura())
                        .geograficaId(pm.getGeograficaId())
                        .build())
                .orElseThrow(() -> new OrdenPagoException(
                        "Cannot find ProveedorMovimiento " + proveedorMovimientoId));
    }

    @Override
    public void bloquearMovimientos(List<Long> proveedorMovimientoIds) {
        lockProveedorMovimientosByIdsUseCase.lockProveedorMovimientosByIds(proveedorMovimientoIds);
    }

    @Override
    public List<OrdenPagoMovimiento> findMovimientosByIds(List<Long> proveedorMovimientoIds) {
        return getProveedorMovimientosByIdsUseCase.getProveedorMovimientosByIds(proveedorMovimientoIds).stream()
                .map(pm -> OrdenPagoMovimiento.builder()
                        .proveedorMovimientoId(pm.getProveedorMovimientoId())
                        .proveedorId(pm.getProveedorId())
                        .nombreBeneficiario(pm.getNombreBeneficiario())
                        .comprobanteId(pm.getComprobanteId())
                        .fechaComprobante(pm.getFechaComprobante())
                        .fechaVencimiento(pm.getFechaVencimiento())
                        .prefijo(pm.getPrefijo())
                        .numeroComprobante(pm.getNumeroComprobante())
                        .netoSinDescuento(pm.getNetoSinDescuento())
                        .descuento(pm.getDescuento())
                        .neto(pm.getNeto())
                        .importe(pm.getImporte())
                        .cancelado(pm.getCancelado())
                        .fechaContable(pm.getFechaContable())
                        .ordenContable(pm.getOrdenContable())
                        .concepto(pm.getConcepto())
                        .fechaAnulacion(pm.getFechaAnulacion())
                        .conCargo(pm.getConCargo())
                        .solicitaFactura(pm.getSolicitaFactura())
                        .geograficaId(pm.getGeograficaId())
                        .build())
                .toList();
    }

    @Override
    public OrdenPagoMovimiento createMovimiento(OrdenPagoMovimiento movimiento) {
        var creado = createProveedorMovimientoUseCase.createProveedorMovimiento(
                new CreateProveedorMovimientoUseCase.Request(
                        movimiento.getProveedorId(), movimiento.getNombreBeneficiario(), movimiento.getComprobanteId(),
                        movimiento.getFechaComprobante(), movimiento.getFechaVencimiento(), movimiento.getPrefijo(),
                        movimiento.getNumeroComprobante(), movimiento.getNetoSinDescuento(), movimiento.getDescuento(),
                        movimiento.getNeto(), movimiento.getImporte(), movimiento.getCancelado(),
                        movimiento.getFechaContable(), movimiento.getOrdenContable(), movimiento.getConcepto(),
                        movimiento.getConCargo(), movimiento.getSolicitaFactura(), movimiento.getGeograficaId()));
        return OrdenPagoMovimiento.builder()
                .proveedorMovimientoId(creado.getProveedorMovimientoId())
                .proveedorId(creado.getProveedorId())
                .nombreBeneficiario(creado.getNombreBeneficiario())
                .comprobanteId(creado.getComprobanteId())
                .fechaComprobante(creado.getFechaComprobante())
                .fechaVencimiento(creado.getFechaVencimiento())
                .prefijo(creado.getPrefijo())
                .numeroComprobante(creado.getNumeroComprobante())
                .netoSinDescuento(creado.getNetoSinDescuento())
                .descuento(creado.getDescuento())
                .neto(creado.getNeto())
                .importe(creado.getImporte())
                .cancelado(creado.getCancelado())
                .fechaContable(creado.getFechaContable())
                .ordenContable(creado.getOrdenContable())
                .concepto(creado.getConcepto())
                .fechaAnulacion(creado.getFechaAnulacion())
                .conCargo(creado.getConCargo())
                .solicitaFactura(creado.getSolicitaFactura())
                .geograficaId(creado.getGeograficaId())
                .build();
    }

    @Override
    public void updateMovimientoCancelado(Long proveedorMovimientoId, BigDecimal cancelado) {
        updateProveedorMovimientoCanceladoUseCase.updateCancelado(proveedorMovimientoId, cancelado);
    }

    @Override
    public void updateMovimientoAsiento(Long proveedorMovimientoId, OffsetDateTime fechaContable,
                                        Integer ordenContable) {
        updateProveedorMovimientoCanceladoUseCase.updateAsiento(proveedorMovimientoId, fechaContable, ordenContable);
    }

    @Override
    public boolean existsOrdenPago(Integer prefijo, Long numeroComprobante) {
        return getProveedorMovimientoByOrdenPagoUseCase
                .getProveedorMovimientoByOrdenPago(prefijo, numeroComprobante).isPresent();
    }

    @Override
    public Optional<OrdenPagoMovimiento> findLastOrdenPago(Integer prefijo) {
        return getLastProveedorMovimientoByOrdenPagoUseCase
                .getLastProveedorMovimientoByOrdenPago(prefijo)
                .map(pm -> OrdenPagoMovimiento.builder()
                        .proveedorMovimientoId(pm.getProveedorMovimientoId())
                        .proveedorId(pm.getProveedorId())
                        .nombreBeneficiario(pm.getNombreBeneficiario())
                        .comprobanteId(pm.getComprobanteId())
                        .fechaComprobante(pm.getFechaComprobante())
                        .fechaVencimiento(pm.getFechaVencimiento())
                        .prefijo(pm.getPrefijo())
                        .numeroComprobante(pm.getNumeroComprobante())
                        .netoSinDescuento(pm.getNetoSinDescuento())
                        .descuento(pm.getDescuento())
                        .neto(pm.getNeto())
                        .importe(pm.getImporte())
                        .cancelado(pm.getCancelado())
                        .fechaContable(pm.getFechaContable())
                        .ordenContable(pm.getOrdenContable())
                        .concepto(pm.getConcepto())
                        .fechaAnulacion(pm.getFechaAnulacion())
                        .conCargo(pm.getConCargo())
                        .solicitaFactura(pm.getSolicitaFactura())
                        .geograficaId(pm.getGeograficaId())
                        .build());
    }

    @Override
    public Optional<OrdenPagoMovimiento> findLastByComprobante(Integer prefijo, Integer comprobanteId) {
        return getLastProveedorMovimientoByComprobanteUseCase
                .getLastProveedorMovimientoByComprobante(prefijo, comprobanteId)
                .map(pm -> OrdenPagoMovimiento.builder()
                        .proveedorMovimientoId(pm.getProveedorMovimientoId())
                        .proveedorId(pm.getProveedorId())
                        .nombreBeneficiario(pm.getNombreBeneficiario())
                        .comprobanteId(pm.getComprobanteId())
                        .fechaComprobante(pm.getFechaComprobante())
                        .fechaVencimiento(pm.getFechaVencimiento())
                        .prefijo(pm.getPrefijo())
                        .numeroComprobante(pm.getNumeroComprobante())
                        .netoSinDescuento(pm.getNetoSinDescuento())
                        .descuento(pm.getDescuento())
                        .neto(pm.getNeto())
                        .importe(pm.getImporte())
                        .cancelado(pm.getCancelado())
                        .fechaContable(pm.getFechaContable())
                        .ordenContable(pm.getOrdenContable())
                        .concepto(pm.getConcepto())
                        .fechaAnulacion(pm.getFechaAnulacion())
                        .conCargo(pm.getConCargo())
                        .solicitaFactura(pm.getSolicitaFactura())
                        .geograficaId(pm.getGeograficaId())
                        .build());
    }

    @Override
    public boolean existsTrazaContableByFactura(Long facturaId) {
        return !getProveedorPagosByFacturaUseCase.getProveedorPagosByFactura(facturaId).isEmpty();
    }

    @Override
    public List<OrdenPagoPago> findPagosByPagoId(Long proveedorMovimientoIdPago) {
        return getProveedorPagosByPagoUseCase.getProveedorPagos(proveedorMovimientoIdPago).stream()
                .map(p -> new OrdenPagoPago(p.proveedorPagoId(), p.proveedorMovimientoIdPago(),
                        p.proveedorMovimientoIdFactura(), p.importeAplicado(), p.fechaPago(), p.trazaContable()))
                .toList();
    }

    @Override
    public List<OrdenPagoProveedorValor> findProveedorValoresByMovimientoId(Long proveedorMovimientoId) {
        return getProveedorValoresUseCase.getProveedorValores(proveedorMovimientoId).stream()
                .map(pv -> new OrdenPagoProveedorValor(pv.proveedorValorId(), pv.proveedorMovimientoId(),
                        pv.orden(), pv.valorMovimientoId()))
                .toList();
    }

    @Override
    public List<OrdenPagoValorMovimiento> findValorMovimientosByIds(List<Long> valorMovimientoIds) {
        return getValorMovimientosByIdInUseCase.getValorMovimientos(valorMovimientoIds).stream()
                .map(vm -> new OrdenPagoValorMovimiento(vm.valorMovimientoId(), vm.valorId(), vm.fechaEmision(),
                        vm.numero(), vm.bancariaIdOrigen(), vm.fechaEfectivizacion(), vm.importe(), vm.estado(),
                        vm.nombreTitular(), vm.cuitTitular(), vm.reemplazo(), vm.fechaContable(), vm.ordenContable(),
                        vm.letras(), vm.fechaContableAnulacion(), vm.ordenContableAnulacion()))
                .toList();
    }

}
