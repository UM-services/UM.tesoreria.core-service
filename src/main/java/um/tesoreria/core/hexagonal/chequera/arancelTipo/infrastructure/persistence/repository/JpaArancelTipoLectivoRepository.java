package um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.persistence.entity.ArancelTipoLectivoEntity;

import java.util.List;

@Repository
public interface JpaArancelTipoLectivoRepository extends JpaRepository<ArancelTipoLectivoEntity, String> {

    List<ArancelTipoLectivoEntity> findAllByLectivoIdIn(List<Integer> lectivoIds);

}
