package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity.OrdenPagoEntregadoEntity;

import java.util.Optional;

@Repository
public interface JpaOrdenPagoEntregadoRepository
        extends JpaRepository<OrdenPagoEntregadoEntity, Long> {
    Optional<OrdenPagoEntregadoEntity> findByOrdenPagoId(Long ordenPagoId);
}
