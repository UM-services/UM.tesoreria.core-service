package um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out;

import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;

public interface ProvinciaFacultadClient {

    Provincia findByUnique(Integer facultadId, Integer provinciaId);
}
