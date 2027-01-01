package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetArticuloByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorArticulosByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorArticuloCompra;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorArticuloCompraRepository;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaProveedorArticuloCompraAdapter implements ProveedorArticuloCompraRepository {

    private final GetProveedorArticulosByProveedorMovimientoIdUseCase proveedorArticulosUseCase;
    private final GetArticuloByIdUseCase getArticuloByIdUseCase;

    @Override
    public List<ProveedorArticuloCompra> findAllByProveedorMovimientoId(Long proveedorMovimientoId,
                                                                       boolean asignables) {
        var articulos = proveedorArticulosUseCase
                .getProveedorArticulosByProveedorMovimientoId(proveedorMovimientoId, asignables);
        List<ProveedorArticuloCompra> result = new ArrayList<>();
        for (var a : articulos) {
            String nombre = a.getArticuloNombre();
            if (nombre == null && a.getArticuloId() != null) {
                nombre = getArticuloByIdUseCase.getArticuloById(a.getArticuloId())
                        .map(art -> art.getNombre())
                        .orElse(null);
            }
            result.add(ProveedorArticuloCompra.builder()
                    .proveedorMovimientoId(a.getProveedorMovimientoId())
                    .orden(a.getOrden())
                    .articuloId(a.getArticuloId())
                    .articuloNombre(nombre)
                    .concepto(a.getConcepto())
                    .cantidad(a.getCantidad())
                    .precioUnitario(a.getPrecioUnitario())
                    .precioFinal(a.getPrecioFinal())
                    .entregado(a.getEntregado())
                    .asignado(a.getAsignado())
                    .build());
        }
        return result;
    }

    @Override
    public List<ProveedorArticuloCompra> findAllByProveedorMovimientoIds(List<Long> proveedorMovimientoIds,
                                                                        boolean asignables) {
        var articulos = proveedorArticulosUseCase
                .getProveedorArticulosByProveedorMovimientoIds(proveedorMovimientoIds, asignables);
        List<ProveedorArticuloCompra> result = new ArrayList<>();
        for (var a : articulos) {
            String nombre = a.getArticuloNombre();
            if (nombre == null && a.getArticuloId() != null) {
                nombre = getArticuloByIdUseCase.getArticuloById(a.getArticuloId())
                        .map(art -> art.getNombre())
                        .orElse(null);
            }
            result.add(ProveedorArticuloCompra.builder()
                    .proveedorMovimientoId(a.getProveedorMovimientoId())
                    .orden(a.getOrden())
                    .articuloId(a.getArticuloId())
                    .articuloNombre(nombre)
                    .concepto(a.getConcepto())
                    .cantidad(a.getCantidad())
                    .precioUnitario(a.getPrecioUnitario())
                    .precioFinal(a.getPrecioFinal())
                    .entregado(a.getEntregado())
                    .asignado(a.getAsignado())
                    .build());
        }
        return result;
    }
}
