package um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out;

import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;

import java.util.List;
import java.util.Optional;

public interface LocalidadRepository {

    List<Localidad> findAllByFacultadIdAndProvinciaId(Integer facultadId, Integer provinciaId);

    Optional<Localidad> findByFacultadIdAndProvinciaIdAndLocalidadId(Integer facultadId, Integer provinciaId,
                                                                      Integer localidadId);

    Optional<Localidad> findByFacultadIdAndProvinciaIdAndNombre(Integer facultadId, Integer provinciaId, String nombre);

    Optional<Localidad> findTopByFacultadIdAndProvinciaId(Integer facultadId, Integer provinciaId);

    Localidad save(Localidad localidad);
}
