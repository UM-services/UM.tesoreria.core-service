package um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.entity.CarreraEntity;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaCarreraRepository extends JpaRepository<CarreraEntity, Long> {

    List<CarreraEntity> findAllByFacultadIdOrderByUniqueIdDesc(Integer facultadId);

    Optional<CarreraEntity> findByFacultadIdAndPlanIdAndCarreraId(Integer facultadId, Integer planId, Integer carreraId);

    Optional<CarreraEntity> findByUniqueId(Long uniqueId);

}
