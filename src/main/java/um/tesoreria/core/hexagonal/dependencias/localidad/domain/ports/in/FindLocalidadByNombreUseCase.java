package um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;

import java.util.Optional;

public interface FindLocalidadByNombreUseCase {

    Optional<Localidad> findByNombre(Integer facultadId, Integer provinciaId, String nombre);
}
