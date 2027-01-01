package um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;

import java.util.Optional;

public interface FindLastLocalidadUseCase {

    Optional<Localidad> findLast(Integer facultadId, Integer provinciaId);
}
