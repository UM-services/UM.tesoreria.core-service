package um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.entity.ProveedorArticuloTrackEntity;

import java.util.List;

@Repository
public interface JpaProveedorArticuloTrackRepository
        extends JpaRepository<ProveedorArticuloTrackEntity, Long> {

    List<ProveedorArticuloTrackEntity> findAllByProveedorArticuloId(Long proveedorArticuloId);

    void deleteAllByProveedorArticuloIdAndTrackId(Long proveedorArticuloId, Long trackId);

    void deleteAllByProveedorArticuloIdIn(List<Long> proveedorArticuloIds);
}
