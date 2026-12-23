package um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProveedorArticuloRepository {

    List<ProveedorArticulo> findAllByProveedorMovimientoId(Long proveedorMovimientoId);

    List<ProveedorArticulo> findAllByProveedorMovimientoIdIn(List<Long> proveedorMovimientoIds);

    List<ProveedorArticulo> findAllByProveedorMovimientoIdInOrderByOrden(List<Long> proveedorMovimientoIds);

    List<ProveedorArticulo> findAllByProveedorArticuloIdIn(Collection<Long> proveedorArticuloIds);

    List<ProveedorArticulo> findAllByProveedorMovimientoIdInAndEntregadoOrderByOrden(
            List<Long> proveedorMovimientoIds, BigDecimal entregado);

    List<ProveedorArticulo> findAllByProveedorMovimientoIdOrderByOrden(Long proveedorMovimientoId);

    List<ProveedorArticulo> findAllByProveedorMovimientoIdAndEntregadoOrderByOrden(
            Long proveedorMovimientoId, BigDecimal entregado);

    Optional<ProveedorArticulo> findById(Long proveedorArticuloId);

    ProveedorArticulo save(ProveedorArticulo proveedorArticulo);

    void deleteById(Long proveedorArticuloId);

    void deleteAllByIdIn(List<Long> proveedorArticuloIds);
}
