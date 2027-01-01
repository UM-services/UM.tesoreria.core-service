package um.tesoreria.core.hexagonal.dependencias.geografica.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.dependencias.geografica.infrastructure.persistence.entity.GeograficaLectivoEntity;

import java.util.List;

@Repository
public interface JpaGeograficaLectivoRepository extends JpaRepository<GeograficaLectivoEntity, String> {

    List<GeograficaLectivoEntity> findAllByLectivoId(Integer lectivoId);
}
