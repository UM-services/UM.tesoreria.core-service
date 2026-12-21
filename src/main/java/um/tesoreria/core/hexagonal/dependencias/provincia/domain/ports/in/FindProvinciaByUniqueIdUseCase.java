package um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;

import java.util.Optional;

public interface FindProvinciaByUniqueIdUseCase {

    Optional<Provincia> findByUniqueId(Long uniqueId);
}
