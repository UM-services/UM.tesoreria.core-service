package um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;

import java.util.List;

public interface GetLocalidadesByProvinciaUseCase {

    List<Localidad> getByProvincia(Integer facultadId, Integer provinciaId);
}
