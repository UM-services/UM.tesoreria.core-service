package um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;

public interface CreateLocalidadUseCase {

    Localidad create(Localidad localidad);
}
