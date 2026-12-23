package um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.entity.EntregaDetalleEntity;

import java.util.List;

@Repository
public interface JpaEntregaDetalleRepository extends JpaRepository<EntregaDetalleEntity, Long>, JpaEntregaDetalleRepositoryCustom {

    List<EntregaDetalleEntity> findAllByProveedorMovimientoIdInOrderByProveedorMovimientoIdAscOrdenAsc(
            List<Long> proveedorMovimientoIds);

    List<EntregaDetalleEntity> findAllByProveedorMovimientoIdOrderByOrden(Long proveedorMovimientoId);

    List<EntregaDetalleEntity> findAllByProveedorMovimientoIdInOrderByOrden(List<Long> proveedorMovimientoIds);

    List<EntregaDetalleEntity> findAllByEntregaIdOrderByOrden(Long entregaId);

    List<EntregaDetalleEntity> findAllByProveedorMovimientoIdAndOrden(Long proveedorMovimientoId, Integer orden);

    List<EntregaDetalleEntity> findAllByProveedorArticuloId(Long proveedorArticuloId);

    void deleteByEntregaDetalleId(Long entregaDetalleId);
}
