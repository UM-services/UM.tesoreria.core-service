package um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.in.CompraFormalizacionProcesoUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.domain.model.CompraFormalizacionDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.domain.model.CompraFormalizacionItemDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.domain.ports.out.CompraRecepcionFormalizacionGateway;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompraRecepcionFormalizacionGatewayAdapter implements CompraRecepcionFormalizacionGateway {

    private final CompraFormalizacionProcesoUseCase compraFormalizacionProcesoUseCase;

    @Override
    public List<CompraFormalizacionDatos> listarPorEjercicio(Integer ejercicioId) {
        return compraFormalizacionProcesoUseCase.listarPorEjercicio(ejercicioId).stream()
                .map(oc -> CompraFormalizacionDatos.builder()
                        .compraFormalizacionId(oc.getCompraFormalizacionId())
                        .numero(oc.getNumero())
                        .numeroExterno(oc.getNumeroExterno())
                        .ejercicioId(oc.getEjercicioId())
                        .fecha(oc.getFecha())
                        .proveedorId(oc.getProveedorId())
                        .monto(oc.getMonto())
                        .moneda(oc.getMoneda())
                        .items(oc.getItems() == null ? List.of() : oc.getItems().stream()
                                .map(item -> CompraFormalizacionItemDatos.builder()
                                        .compraFormalizacionItemId(item.getCompraFormalizacionItemId())
                                        .compraPedidoItemId(item.getCompraPedidoItemId())
                                        .orden(item.getOrden())
                                        .cantidad(item.getCantidad())
                                        .unidad(item.getUnidad())
                                        .descripcion(item.getDescripcion())
                                        .especificaciones(item.getEspecificaciones())
                                        .precioUnitario(item.getPrecioUnitario())
                                        .subtotal(item.getSubtotal())
                                        .marca(item.getMarca())
                                        .build())
                                .toList())
                        .build())
                .toList();
    }

    @Override
    public Optional<CompraFormalizacionDatos> findById(Long compraFormalizacionId) {
        return compraFormalizacionProcesoUseCase.getById(compraFormalizacionId)
                .map(oc -> CompraFormalizacionDatos.builder()
                        .compraFormalizacionId(oc.getCompraFormalizacionId())
                        .numero(oc.getNumero())
                        .numeroExterno(oc.getNumeroExterno())
                        .ejercicioId(oc.getEjercicioId())
                        .fecha(oc.getFecha())
                        .proveedorId(oc.getProveedorId())
                        .monto(oc.getMonto())
                        .moneda(oc.getMoneda())
                        .items(oc.getItems() == null ? List.of() : oc.getItems().stream()
                                .map(item -> CompraFormalizacionItemDatos.builder()
                                        .compraFormalizacionItemId(item.getCompraFormalizacionItemId())
                                        .compraPedidoItemId(item.getCompraPedidoItemId())
                                        .orden(item.getOrden())
                                        .cantidad(item.getCantidad())
                                        .unidad(item.getUnidad())
                                        .descripcion(item.getDescripcion())
                                        .especificaciones(item.getEspecificaciones())
                                        .precioUnitario(item.getPrecioUnitario())
                                        .subtotal(item.getSubtotal())
                                        .marca(item.getMarca())
                                        .build())
                                .toList())
                        .build());
    }

}
