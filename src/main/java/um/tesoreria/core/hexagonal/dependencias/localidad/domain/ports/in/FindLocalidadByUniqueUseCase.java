package um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;

import java.util.Optional;

public interface FindLocalidadByUniqueUseCase {

    Optional<Localidad> findByUnique(Integer facultadId, Integer provinciaId, Integer localidadId);
}
