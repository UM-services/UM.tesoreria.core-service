package um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.out;

import java.util.Optional;

public interface UbicacionNombrePort {

    Optional<String> findProvinciaNombre(Integer facultadId, Integer provinciaId);

    Optional<String> findLocalidadNombre(Integer facultadId, Integer provinciaId, Integer localidadId);
}
