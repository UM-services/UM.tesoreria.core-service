package um.tesoreria.core.hexagonal.umhub.consulta.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.FindLocalidadByUniqueUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByUniqueUseCase;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.out.UbicacionNombrePort;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UbicacionNombreAdapter implements UbicacionNombrePort {

    private final FindProvinciaByUniqueUseCase findProvinciaByUniqueUseCase;
    private final FindLocalidadByUniqueUseCase findLocalidadByUniqueUseCase;

    @Override
    public Optional<String> findProvinciaNombre(Integer facultadId, Integer provinciaId) {
        return findProvinciaByUniqueUseCase.findByUnique(facultadId, provinciaId)
                .map(provincia -> provincia.getNombre());
    }

    @Override
    public Optional<String> findLocalidadNombre(Integer facultadId, Integer provinciaId, Integer localidadId) {
        return findLocalidadByUniqueUseCase.findByUnique(facultadId, provinciaId, localidadId)
                .map(localidad -> localidad.getNombre());
    }
}
