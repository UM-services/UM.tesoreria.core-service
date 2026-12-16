package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.entity.IntentoFacturacionEntity;

import java.util.Optional;

@Repository
public interface JpaIntentoFacturacionRepository extends JpaRepository<IntentoFacturacionEntity, Long> {

    long countByTrabajoId(Long trabajoId);

    Optional<IntentoFacturacionEntity> findFirstByTrabajoIdOrderByNumeroIntentoDesc(Long trabajoId);
}
