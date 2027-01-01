package um.tesoreria.core.hexagonal.contable.ingresoPeriodo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.infrastructure.persistence.entity.IngresoPeriodoEntity;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.infrastructure.persistence.entity.IngresoPeriodoEntityId;

import java.util.List;

@Repository
public interface JpaIngresoPeriodoRepository extends JpaRepository<IngresoPeriodoEntity, IngresoPeriodoEntityId> {
    List<IngresoPeriodoEntity> findAllByAnhoAndMesOrderByFacultadIdAscGeograficaIdAscTipopagoIdAsc(
            Integer anho, Integer mes);
}
