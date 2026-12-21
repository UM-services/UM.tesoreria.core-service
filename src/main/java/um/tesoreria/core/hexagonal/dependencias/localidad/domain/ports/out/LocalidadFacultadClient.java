package um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out;

import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;

public interface LocalidadFacultadClient {

    Localidad findByUnique(Integer facultadId, Integer provinciaId, Integer localidadId);
}
