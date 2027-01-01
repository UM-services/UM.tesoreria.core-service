package um.tesoreria.core.hexagonal.personas.postal.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.personas.postal.infrastructure.persistence.entity.PostalEntity;

import java.util.Optional;

@Repository
public interface JpaPostalRepository extends JpaRepository<PostalEntity, Integer> {

    Optional<PostalEntity> findByCodigopostal(Integer codigopostal);

}
