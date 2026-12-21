package um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.entity.ProveedorArticuloEntity;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

@Repository
public interface JpaProveedorArticuloRepository extends JpaRepository<ProveedorArticuloEntity, Long> {

    List<ProveedorArticuloEntity> findAllByProveedorMovimientoIdOrderByOrdenAsc(Long proveedorMovimientoId);

    List<ProveedorArticuloEntity> findAllByProveedorMovimientoIdInOrderByProveedorMovimientoIdAscOrdenAsc(
            List<Long> proveedorMovimientoIds);

    List<ProveedorArticuloEntity> findAllByProveedorMovimientoIdInOrderByOrdenAsc(List<Long> proveedorMovimientoIds);

    List<ProveedorArticuloEntity> findAllByProveedorMovimientoIdInAndEntregadoOrderByOrdenAsc(
            List<Long> proveedorMovimientoIds, BigDecimal entregado);

    List<ProveedorArticuloEntity> findAllByProveedorMovimientoIdAndEntregadoOrderByOrdenAsc(
            Long proveedorMovimientoId, BigDecimal entregado);

    List<ProveedorArticuloEntity> findAllByProveedorArticuloIdIn(Collection<Long> proveedorArticuloIds);

    void deleteAllByProveedorArticuloIdIn(List<Long> proveedorArticuloIds);
}
