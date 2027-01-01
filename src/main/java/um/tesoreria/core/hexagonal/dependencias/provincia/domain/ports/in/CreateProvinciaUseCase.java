package um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;

public interface CreateProvinciaUseCase {

    Provincia create(Provincia provincia);
}
