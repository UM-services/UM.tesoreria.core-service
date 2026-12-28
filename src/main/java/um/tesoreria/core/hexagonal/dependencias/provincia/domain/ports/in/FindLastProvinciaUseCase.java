package um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;

import java.util.Optional;

public interface FindLastProvinciaUseCase {

    Optional<Provincia> findLastByFacultadId(Integer facultadId);
}
