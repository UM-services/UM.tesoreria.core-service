package um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.entity.CarreraKeyEntity;

import java.util.List;

@Repository
public interface JpaCarreraKeyRepository extends JpaRepository<CarreraKeyEntity, String> {

    List<CarreraKeyEntity> findAllByFacultadId(Integer facultadId);
}
