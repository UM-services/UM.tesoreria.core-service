package um.tesoreria.core.hexagonal.dependencias.facultadGrupo.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.infrastructure.persistence.entity.FacultadGrupoEntity;

@Repository
public interface JpaFacultadGrupoRepository extends JpaRepository<FacultadGrupoEntity, Integer> {

    List<FacultadGrupoEntity> findAllByGrupo(int grupo);

}
