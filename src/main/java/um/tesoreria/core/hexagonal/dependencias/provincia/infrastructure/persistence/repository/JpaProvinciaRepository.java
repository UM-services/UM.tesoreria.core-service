package um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.persistence.entity.ProvinciaEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaProvinciaRepository extends JpaRepository<ProvinciaEntity, Long> {

    List<ProvinciaEntity> findAllByFacultadId(Integer facultadId);

    Optional<ProvinciaEntity> findByUniqueId(Long uniqueId);

    Optional<ProvinciaEntity> findByFacultadIdAndProvinciaId(Integer facultadId, Integer provinciaId);

    Optional<ProvinciaEntity> findByFacultadIdAndNombre(Integer facultadId, String nombre);

    Optional<ProvinciaEntity> findTopByFacultadId(Integer facultadId);
}
