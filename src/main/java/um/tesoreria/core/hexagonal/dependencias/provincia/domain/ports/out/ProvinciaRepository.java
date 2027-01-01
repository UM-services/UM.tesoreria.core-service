package um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out;

import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;

import java.util.List;
import java.util.Optional;

public interface ProvinciaRepository {

    List<Provincia> findAllByFacultadId(Integer facultadId);

    Optional<Provincia> findByUniqueId(Long uniqueId);

    Optional<Provincia> findByFacultadIdAndProvinciaId(Integer facultadId, Integer provinciaId);

    Optional<Provincia> findByFacultadIdAndNombre(Integer facultadId, String nombre);

    Optional<Provincia> findTopByFacultadId(Integer facultadId);

    Provincia save(Provincia provincia);
}
