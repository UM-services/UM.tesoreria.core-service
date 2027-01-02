package um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValorReferencia;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.persistence.entity.ProveedorValorEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaProveedorValorRepository extends JpaRepository<ProveedorValorEntity, Long> {

    List<ProveedorValorEntity> findAllByProveedorMovimientoIdOrderByOrdenAsc(Long proveedorMovimientoId);

    List<ProveedorValorReferencia> findAllByProveedorMovimientoIdIn(List<Long> proveedorMovimientoIds);

    List<ProveedorValorEntity> findAllByValorMovimientoId(Long valorMovimientoId);

    Optional<ProveedorValorEntity> findFirstByValorMovimientoId(Long valorMovimientoId);

    Optional<ProveedorValorEntity> findFirstByProveedorMovimientoIdOrderByOrdenDesc(Long proveedorMovimientoId);

    Optional<ProveedorValorEntity> findByProveedorValorId(Long proveedorValorId);

    void deleteByProveedorValorId(Long proveedorValorId);

    void deleteAllByProveedorValorIdIn(List<Long> proveedorValorIds);
}
