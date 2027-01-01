package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.entity.FacultadLectivoEntity;

import java.util.List;

@Repository
public interface JpaFacultadLectivoRepository extends JpaRepository<FacultadLectivoEntity, String> {

    List<FacultadLectivoEntity> findAllByLectivoIdAndFacultadIdIn(Integer lectivoId, List<Integer> facultades);
}
