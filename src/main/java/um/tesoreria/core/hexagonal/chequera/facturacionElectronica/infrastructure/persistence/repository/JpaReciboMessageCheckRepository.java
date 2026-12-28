package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity.ReciboMessageCheckEntity;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaReciboMessageCheckRepository extends JpaRepository<ReciboMessageCheckEntity, UUID> {

    Optional<ReciboMessageCheckEntity> findByReciboMessageCheckId(UUID reciboMessageCheckId);

}
