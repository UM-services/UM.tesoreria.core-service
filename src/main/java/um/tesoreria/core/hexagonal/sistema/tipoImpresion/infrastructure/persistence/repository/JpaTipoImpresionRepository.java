package um.tesoreria.core.hexagonal.sistema.tipoImpresion.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.infrastructure.persistence.entity.TipoImpresionEntity;

import java.util.Optional;

@Repository
public interface JpaTipoImpresionRepository extends JpaRepository<TipoImpresionEntity, Integer> {

    Optional<TipoImpresionEntity> findByTipoImpresionId(Integer tipoImpresionId);

}
