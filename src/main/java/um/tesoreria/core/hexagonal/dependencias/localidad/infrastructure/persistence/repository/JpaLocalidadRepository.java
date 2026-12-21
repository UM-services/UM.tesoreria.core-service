package um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.persistence.entity.LocalidadEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaLocalidadRepository extends JpaRepository<LocalidadEntity, Long> {

    List<LocalidadEntity> findAllByFacultadIdAndProvinciaId(Integer facultadId, Integer provinciaId);

    Optional<LocalidadEntity> findByFacultadIdAndProvinciaIdAndNombre(Integer facultadId, Integer provinciaId,
                                                                      String nombre);

    Optional<LocalidadEntity> findTopByFacultadIdAndProvinciaId(Integer facultadId, Integer provinciaId);

    Optional<LocalidadEntity> findByFacultadIdAndProvinciaIdAndLocalidadId(Integer facultadId, Integer provinciaId,
                                                                           Integer localidadId);
}
