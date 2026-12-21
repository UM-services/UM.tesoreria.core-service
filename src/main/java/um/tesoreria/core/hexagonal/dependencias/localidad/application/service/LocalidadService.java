package um.tesoreria.core.hexagonal.dependencias.localidad.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.dependencias.localidad.application.exception.LocalidadException;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.CreateLocalidadUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.FindLastLocalidadUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.FindLocalidadByNombreUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.FindLocalidadByUniqueUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.GetLocalidadesByProvinciaUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocalidadService {

    private final GetLocalidadesByProvinciaUseCase getLocalidadesByProvinciaUseCase;
    private final FindLocalidadByUniqueUseCase findLocalidadByUniqueUseCase;
    private final FindLocalidadByNombreUseCase findLocalidadByNombreUseCase;
    private final FindLastLocalidadUseCase findLastLocalidadUseCase;
    private final CreateLocalidadUseCase createLocalidadUseCase;

    public List<Localidad> findAllByProvinciaId(Integer facultadId, Integer provinciaId) {
        return getLocalidadesByProvinciaUseCase.getByProvincia(facultadId, provinciaId);
    }

    public Localidad findByUnique(Integer facultadId, Integer provinciaId, Integer localidadId) {
        return findLocalidadByUniqueUseCase.findByUnique(facultadId, provinciaId, localidadId)
                .orElseThrow(() -> new LocalidadException(facultadId, provinciaId, localidadId));
    }

    public Localidad findByNombre(Integer facultadId, Integer provinciaId, String nombre) {
        return findLocalidadByNombreUseCase.findByNombre(facultadId, provinciaId, nombre)
                .orElseThrow(() -> new LocalidadException(facultadId, provinciaId, nombre));
    }

    public Localidad findLast(Integer facultadId, Integer provinciaId) {
        return findLastLocalidadUseCase.findLast(facultadId, provinciaId)
                .orElseGet(() -> Localidad.builder()
                        .uniqueId(null)
                        .facultadId(facultadId)
                        .provinciaId(provinciaId)
                        .localidadId(0)
                        .nombre("")
                        .build());
    }

    public Localidad add(Localidad localidad) {
        return createLocalidadUseCase.create(localidad);
    }
}
