package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.entity.ProveedorComprobanteEntity;

import java.util.List;

@Repository
public interface JpaProveedorComprobanteRepository extends JpaRepository<ProveedorComprobanteEntity, Long> {
    List<ProveedorComprobanteEntity> findAllByProveedorMovimientoIdOrdenPago(Long proveedorMovimientoId);
}
