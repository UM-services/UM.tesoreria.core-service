package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.persistence.entity.DomicilioKeyEntity;

import java.util.List;

@Repository
public interface JpaDomicilioKeyRepository extends JpaRepository<DomicilioKeyEntity, String> {
    List<DomicilioKeyEntity> findAllByUnifiedIn(List<String> keys);
}
