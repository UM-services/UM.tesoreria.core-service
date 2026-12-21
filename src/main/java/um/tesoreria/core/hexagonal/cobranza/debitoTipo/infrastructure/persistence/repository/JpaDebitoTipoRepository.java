package um.tesoreria.core.hexagonal.cobranza.debitoTipo.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.infrastructure.persistence.entity.DebitoTipoEntity;

@Repository
public interface JpaDebitoTipoRepository extends JpaRepository<DebitoTipoEntity, Integer> {

    Optional<DebitoTipoEntity> findByDebitoTipoId(Integer debitoTipoId);

}
