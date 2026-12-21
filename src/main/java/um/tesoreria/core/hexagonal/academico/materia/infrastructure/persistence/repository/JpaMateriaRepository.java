package um.tesoreria.core.hexagonal.academico.materia.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.academico.materia.infrastructure.persistence.entity.MateriaEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaMateriaRepository extends JpaRepository<MateriaEntity, Long> {

    List<MateriaEntity> findAllByFacultadId(Integer facultadId);

    Optional<MateriaEntity> findByFacultadIdAndPlanIdAndMateriaId(Integer facultadId, Integer planId, String materiaId);
}
