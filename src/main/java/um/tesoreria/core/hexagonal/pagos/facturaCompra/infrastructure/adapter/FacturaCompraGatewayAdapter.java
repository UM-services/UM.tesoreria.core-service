package um.tesoreria.core.hexagonal.pagos.facturaCompra.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetArticuloByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedorByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.CreateProveedorArticuloFacturaUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorArticulosByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.CreateProveedorMovimientoFacturaUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.FindProveedorMovimientoByComprobanteUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ArticuloFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ComprobanteFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.CuentaMovimientoFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorArticuloFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorMovimientoFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorMovimientoFacturaCommand;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.ports.out.FacturaCompraGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class FacturaCompraGatewayAdapter implements FacturaCompraGateway {

    private final GetProveedorByIdUseCase getProveedorByIdUseCase;
    private final GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    private final GetProveedorMovimientoByIdUseCase getProveedorMovimientoByIdUseCase;
    private final FindProveedorMovimientoByComprobanteUseCase findProveedorMovimientoByComprobanteUseCase;
    private final CreateProveedorMovimientoFacturaUseCase createProveedorMovimientoFacturaUseCase;
    private final GetProveedorArticulosByProveedorMovimientoIdUseCase getProveedorArticulosByProveedorMovimientoIdUseCase;
    private final CreateProveedorArticuloFacturaUseCase createProveedorArticuloFacturaUseCase;
    private final GetArticuloByIdUseCase getArticuloByIdUseCase;
    private final ReservarOrdenContableUseCase reservarOrdenContableUseCase;
    private final AsientoHeaderUseCase asientoHeaderUseCase;
    private final CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    private final FindAllByAsientoUseCase findAllByAsientoUseCase;
    private final GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;

    @Override
    public Optional<ProveedorFactura> findProveedor(Integer proveedorId) {
        return getProveedorByIdUseCase.getProveedorById(proveedorId)
                .map(proveedor -> new ProveedorFactura(proveedor.getProveedorId(), proveedor.getRazonSocial(),
                        proveedor.getNumeroCuenta()));
    }

    @Override
    public Optional<ComprobanteFactura> findComprobante(Integer comprobanteId) {
        return getComprobanteByIdUseCase.getComprobanteById(comprobanteId)
                .map(comprobante -> new ComprobanteFactura(comprobante.getComprobanteId(),
                        comprobante.getDescripcion(), comprobante.getDebita()));
    }

    @Override
    public Optional<ProveedorMovimientoFactura> findMovimientoByComprobante(Integer proveedorId,
                                                                            Integer comprobanteId,
                                                                            Integer prefijo,
                                                                            Long numeroComprobante) {
        return findProveedorMovimientoByComprobanteUseCase
                .findByComprobante(proveedorId, comprobanteId, prefijo, numeroComprobante)
                .map(m -> new ProveedorMovimientoFactura(
                        m.getProveedorMovimientoId(),
                        m.getProveedorId(),
                        m.getNombreBeneficiario(),
                        m.getComprobanteId(),
                        m.getPrefijo(),
                        m.getNumeroComprobante(),
                        m.getFechaComprobante(),
                        m.getFechaVencimiento(),
                        m.getNeto(),
                        m.getImporte(),
                        m.getConcepto(),
                        m.getGeograficaId(),
                        m.getFechaContable(),
                        m.getOrdenContable()));
    }

    @Override
    public Optional<ProveedorMovimientoFactura> findMovimientoById(Long proveedorMovimientoId) {
        return getProveedorMovimientoByIdUseCase.getProveedorMovimientoById(proveedorMovimientoId)
                .map(m -> new ProveedorMovimientoFactura(
                        m.getProveedorMovimientoId(),
                        m.getProveedorId(),
                        m.getNombreBeneficiario(),
                        m.getComprobanteId(),
                        m.getPrefijo(),
                        m.getNumeroComprobante(),
                        m.getFechaComprobante(),
                        m.getFechaVencimiento(),
                        m.getNeto(),
                        m.getImporte(),
                        m.getConcepto(),
                        m.getGeograficaId(),
                        m.getFechaContable(),
                        m.getOrdenContable()));
    }

    @Override
    public ProveedorMovimientoFactura createMovimiento(ProveedorMovimientoFacturaCommand movimiento) {
        var saved = createProveedorMovimientoFacturaUseCase.create(
                new CreateProveedorMovimientoFacturaUseCase.Request(
                        movimiento.proveedorId(),
                        movimiento.nombreBeneficiario(),
                        movimiento.comprobanteId(),
                        movimiento.fechaComprobante(),
                        movimiento.fechaVencimiento(),
                        movimiento.prefijo(),
                        movimiento.numeroComprobante(),
                        movimiento.netoSinDescuento(),
                        movimiento.descuento(),
                        movimiento.neto(),
                        movimiento.importe(),
                        movimiento.cancelado(),
                        movimiento.fechaContable(),
                        movimiento.ordenContable(),
                        movimiento.concepto(),
                        movimiento.conCargo(),
                        movimiento.solicitaFactura(),
                        movimiento.geograficaId()));
        return new ProveedorMovimientoFactura(
                saved.getProveedorMovimientoId(),
                saved.getProveedorId(),
                saved.getNombreBeneficiario(),
                saved.getComprobanteId(),
                saved.getPrefijo(),
                saved.getNumeroComprobante(),
                saved.getFechaComprobante(),
                saved.getFechaVencimiento(),
                saved.getNeto(),
                saved.getImporte(),
                saved.getConcepto(),
                saved.getGeograficaId(),
                saved.getFechaContable(),
                saved.getOrdenContable());
    }

    @Override
    public List<ProveedorArticuloFactura> findArticulos(Long proveedorMovimientoId) {
        return getProveedorArticulosByProveedorMovimientoIdUseCase
                .getProveedorArticulosByProveedorMovimientoId(proveedorMovimientoId, false)
                .stream()
                .map(a -> new ProveedorArticuloFactura(
                        a.getProveedorArticuloId(),
                        a.getProveedorMovimientoId(),
                        a.getOrden(),
                        a.getArticuloId(),
                        a.getCantidad(),
                        a.getConcepto(),
                        a.getPrecioUnitario(),
                        a.getPrecioFinal(),
                        a.getEntregado(),
                        a.getAsignado(),
                        a.getArticuloNombre()))
                .toList();
    }

    @Override
    public void saveArticulo(ProveedorArticuloFactura articulo) {
        createProveedorArticuloFacturaUseCase.create(new CreateProveedorArticuloFacturaUseCase.Request(
                articulo.proveedorMovimientoId(),
                articulo.orden(),
                articulo.articuloId(),
                articulo.cantidad(),
                articulo.concepto(),
                articulo.precioUnitario(),
                articulo.precioFinal(),
                articulo.entregado(),
                articulo.asignado()));
    }

    @Override
    public Optional<ArticuloFactura> findArticulo(Long articuloId) {
        return getArticuloByIdUseCase.getArticuloById(articuloId)
                .map(articulo -> new ArticuloFactura(articulo.getArticuloId(), articulo.getNombre(),
                        articulo.getNumeroCuenta(), articulo.getDirecto()));
    }

    @Override
    public Integer reservarOrdenContable(OffsetDateTime fecha) {
        return reservarOrdenContableUseCase.reservar(fecha);
    }

    @Override
    public void createAsientoHeader(OffsetDateTime fecha, Integer orden, String vinculo) {
        asientoHeaderUseCase.create(fecha, orden, vinculo, null);
    }

    @Override
    public CuentaMovimientoFactura createCuentaMovimiento(CuentaMovimientoFactura movimiento) {
        var saved = createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(
                movimiento.fechaContable(),
                movimiento.ordenContable(),
                movimiento.item(),
                movimiento.numeroCuenta(),
                movimiento.debita(),
                movimiento.comprobanteId(),
                movimiento.concepto(),
                movimiento.importe(),
                null,
                null,
                null,
                movimiento.proveedorMovimientoId(),
                null,
                null,
                null);
        return new CuentaMovimientoFactura(
                saved.getCuentaMovimientoId(),
                saved.getFechaContable(),
                saved.getOrdenContable(),
                saved.getItem(),
                saved.getNumeroCuenta(),
                saved.getDebita(),
                saved.getComprobanteId(),
                saved.getConcepto(),
                saved.getImporte(),
                saved.getProveedorMovimientoId(),
                saved.getCuenta() != null ? saved.getCuenta().getNombre() : null);
    }

    @Override
    public List<CuentaMovimientoFactura> findCuentaMovimientosByAsiento(OffsetDateTime fecha, Integer orden,
                                                                        Integer itemDesde, Integer debita) {
        return findAllByAsientoUseCase.findAllByAsiento(fecha, orden, itemDesde, debita)
                .stream()
                .map(m -> new CuentaMovimientoFactura(
                        m.getCuentaMovimientoId(),
                        m.getFechaContable(),
                        m.getOrdenContable(),
                        m.getItem(),
                        m.getNumeroCuenta(),
                        m.getDebita(),
                        m.getComprobanteId(),
                        m.getConcepto(),
                        m.getImporte(),
                        m.getProveedorMovimientoId(),
                        m.getCuenta() != null ? m.getCuenta().getNombre() : null))
                .toList();
    }

    @Override
    public Map<BigDecimal, String> findCuentaNombres(List<BigDecimal> numerosCuenta) {
        return getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(numerosCuenta)
                .stream()
                .filter(cuenta -> cuenta.getNumeroCuenta() != null)
                .collect(Collectors.toMap(
                        cuenta -> cuenta.getNumeroCuenta(),
                        cuenta -> cuenta.getNombre() == null ? "" : cuenta.getNombre(),
                        (primero, segundo) -> primero));
    }
}
