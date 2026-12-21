package um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;

import java.util.List;

public interface GetProvinciasByFacultadIdUseCase {

    List<Provincia> getByFacultadId(Integer facultadId);
}
