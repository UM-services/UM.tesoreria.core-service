package um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ArticuloFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ComprobanteFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.CuentaMovimientoFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorArticuloFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorMovimientoFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorMovimientoFacturaCommand;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface FacturaCompraGateway {

    Optional<ProveedorFactura> findProveedor(Integer proveedorId);

    Optional<ComprobanteFactura> findComprobante(Integer comprobanteId);

    Optional<ProveedorMovimientoFactura> findMovimientoByComprobante(Integer proveedorId, Integer comprobanteId,
                                                                     Integer prefijo, Long numeroComprobante);

    Optional<ProveedorMovimientoFactura> findMovimientoById(Long proveedorMovimientoId);

    ProveedorMovimientoFactura createMovimiento(ProveedorMovimientoFacturaCommand movimiento);

    List<ProveedorArticuloFactura> findArticulos(Long proveedorMovimientoId);

    void saveArticulo(ProveedorArticuloFactura articulo);

    Optional<ArticuloFactura> findArticulo(Long articuloId);

    Integer reservarOrdenContable(OffsetDateTime fecha);

    void createAsientoHeader(OffsetDateTime fecha, Integer orden, String vinculo);

    CuentaMovimientoFactura createCuentaMovimiento(CuentaMovimientoFactura movimiento);

    List<CuentaMovimientoFactura> findCuentaMovimientosByAsiento(OffsetDateTime fecha, Integer orden,
                                                                 Integer itemDesde, Integer debita);

    Map<BigDecimal, String> findCuentaNombres(List<BigDecimal> numerosCuenta);
}
