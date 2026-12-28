package um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacion.domain.ports.in.CompraCotizacionProcesoUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionAdjudicacionDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionItemDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionPrecioDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionProcesoDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionProveedorDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.PedidoItemDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.out.CompraFormalizacionCotizacionGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedidoItem.domain.ports.in.CompraPedidoItemDatosUseCase;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompraFormalizacionCotizacionGatewayAdapter implements CompraFormalizacionCotizacionGateway {

    private final CompraCotizacionProcesoUseCase compraCotizacionProcesoUseCase;
    private final CompraPedidoItemDatosUseCase compraPedidoItemDatosUseCase;

    @Override
    public Optional<CotizacionAdjudicacionDatos> findAdjudicacion(Long compraCotizacionId) {
        return compraCotizacionProcesoUseCase.adjudicacion(compraCotizacionId)
                .map(adjudicacion -> CotizacionAdjudicacionDatos.builder()
                        .compraAdjudicacionId(adjudicacion.getCompraAdjudicacionId())
                        .compraCotizacionId(adjudicacion.getCompraCotizacionId())
                        .compraCotizacionProveedorId(adjudicacion.getCompraCotizacionProveedorId())
                        .proveedorAdjudicadoId(adjudicacion.getProveedorAdjudicadoId())
                        .monto(adjudicacion.getMonto())
                        .adjudicada(adjudicacion.getDecision() != null
                                && "ADJUDICADA".equals(adjudicacion.getDecision().name()))
                        .build());
    }

    @Override
    public List<CotizacionProcesoDatos> listarAdjudicadas(Integer ejercicioId) {
        return compraCotizacionProcesoUseCase.listarAdjudicadas(ejercicioId).stream()
                .map(proceso -> CotizacionProcesoDatos.builder()
                        .compraCotizacionId(proceso.getCompraCotizacionId())
                        .numero(proceso.getNumero())
                        .ejercicioId(proceso.getEjercicioId())
                        .fecha(proceso.getFecha())
                        .items(proceso.getItems() == null ? List.of() : proceso.getItems().stream()
                                .map(item -> CotizacionItemDatos.builder()
                                        .compraCotizacionItemId(item.getCompraCotizacionItemId())
                                        .compraPedidoItemId(item.getCompraPedidoItemId())
                                        .orden(item.getOrden())
                                        .cantidad(item.getCantidad())
                                        .build())
                                .toList())
                        .proveedores(proceso.getProveedores() == null ? List.of()
                                : proceso.getProveedores().stream()
                                        .map(proveedor -> CotizacionProveedorDatos.builder()
                                                .compraCotizacionProveedorId(
                                                        proveedor.getCompraCotizacionProveedorId())
                                                .proveedorId(proveedor.getProveedorId())
                                                .moneda(proveedor.getMoneda())
                                                .condicionPago(proveedor.getCondicionPago())
                                                .plazoEntrega(proveedor.getPlazoEntrega())
                                                .garantia(proveedor.getGarantia())
                                                .items(proveedor.getItems() == null ? List.of()
                                                        : proveedor.getItems().stream()
                                                                .map(precio -> CotizacionPrecioDatos.builder()
                                                                        .compraCotizacionItemId(
                                                                                precio.getCompraCotizacionItemId())
                                                                        .precioUnitario(precio.getPrecioUnitario())
                                                                        .subtotal(precio.getSubtotal())
                                                                        .marca(precio.getMarca())
                                                                        .build())
                                                                .toList())
                                                .build())
                                        .toList())
                        .build())
                .toList();
    }

    @Override
    public Optional<CotizacionProcesoDatos> findById(Long compraCotizacionId) {
        return compraCotizacionProcesoUseCase.getById(compraCotizacionId)
                .map(proceso -> CotizacionProcesoDatos.builder()
                        .compraCotizacionId(proceso.getCompraCotizacionId())
                        .numero(proceso.getNumero())
                        .ejercicioId(proceso.getEjercicioId())
                        .fecha(proceso.getFecha())
                        .items(proceso.getItems() == null ? List.of() : proceso.getItems().stream()
                                .map(item -> CotizacionItemDatos.builder()
                                        .compraCotizacionItemId(item.getCompraCotizacionItemId())
                                        .compraPedidoItemId(item.getCompraPedidoItemId())
                                        .orden(item.getOrden())
                                        .cantidad(item.getCantidad())
                                        .build())
                                .toList())
                        .proveedores(proceso.getProveedores() == null ? List.of()
                                : proceso.getProveedores().stream()
                                        .map(proveedor -> CotizacionProveedorDatos.builder()
                                                .compraCotizacionProveedorId(
                                                        proveedor.getCompraCotizacionProveedorId())
                                                .proveedorId(proveedor.getProveedorId())
                                                .moneda(proveedor.getMoneda())
                                                .condicionPago(proveedor.getCondicionPago())
                                                .plazoEntrega(proveedor.getPlazoEntrega())
                                                .garantia(proveedor.getGarantia())
                                                .items(proveedor.getItems() == null ? List.of()
                                                        : proveedor.getItems().stream()
                                                                .map(precio -> CotizacionPrecioDatos.builder()
                                                                        .compraCotizacionItemId(
                                                                                precio.getCompraCotizacionItemId())
                                                                        .precioUnitario(precio.getPrecioUnitario())
                                                                        .subtotal(precio.getSubtotal())
                                                                        .marca(precio.getMarca())
                                                                        .build())
                                                                .toList())
                                                .build())
                                        .toList())
                        .build());
    }

    @Override
    public void formalizarCotizacion(Long compraCotizacionId) {
        compraCotizacionProcesoUseCase.formalizar(compraCotizacionId);
    }

    @Override
    public List<Integer> findPedidoIdsByProceso(Long compraCotizacionId) {
        return compraCotizacionProcesoUseCase.pedidoIdsByProceso(compraCotizacionId);
    }

    @Override
    public List<PedidoItemDatos> findPedidoItems(Integer compraPedidoId) {
        return compraPedidoItemDatosUseCase.findByPedido(compraPedidoId).stream()
                .map(item -> PedidoItemDatos.builder()
                        .compraPedidoItemId(item.compraPedidoItemId())
                        .compraPedidoId(item.compraPedidoId())
                        .orden(item.orden())
                        .unidad(item.unidad())
                        .descripcion(item.descripcion())
                        .especificaciones(item.especificaciones())
                        .build())
                .toList();
    }

}
