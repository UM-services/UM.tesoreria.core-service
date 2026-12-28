package um.tesoreria.core.hexagonal.dependencias.provincia.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.dependencias.provincia.application.exception.ProvinciaException;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.CreateProvinciaUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindLastProvinciaUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByNombreUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByUniqueIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByUniqueUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.GetProvinciasByFacultadIdUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProvinciaService {

    private final GetProvinciasByFacultadIdUseCase getProvinciasByFacultadIdUseCase;
    private final FindProvinciaByUniqueIdUseCase findProvinciaByUniqueIdUseCase;
    private final FindProvinciaByUniqueUseCase findProvinciaByUniqueUseCase;
    private final FindProvinciaByNombreUseCase findProvinciaByNombreUseCase;
    private final FindLastProvinciaUseCase findLastProvinciaUseCase;
    private final CreateProvinciaUseCase createProvinciaUseCase;

    public List<Provincia> findAllByFacultadId(Integer facultadId) {
        return getProvinciasByFacultadIdUseCase.getByFacultadId(facultadId);
    }

    public Provincia findByUniqueId(Long uniqueId) {
        return findProvinciaByUniqueIdUseCase.findByUniqueId(uniqueId)
                .orElseThrow(() -> new ProvinciaException(uniqueId));
    }

    public Provincia findByUnique(Integer facultadId, Integer provinciaId) {
        return findProvinciaByUniqueUseCase.findByUnique(facultadId, provinciaId)
                .orElseThrow(() -> new ProvinciaException(facultadId, provinciaId));
    }

    public Provincia findByNombre(Integer facultadId, String nombre) {
        return findProvinciaByNombreUseCase.findByNombre(facultadId, nombre)
                .orElseThrow(() -> new ProvinciaException(facultadId, nombre));
    }

    public Provincia findLastByFacultadId(Integer facultadId) {
        return findLastProvinciaUseCase.findLastByFacultadId(facultadId)
                .orElseGet(() -> Provincia.builder()
                        .uniqueId(null)
                        .facultadId(facultadId)
                        .provinciaId(0)
                        .nombre("")
                        .codigosantander(null)
                        .build());
    }

    public Provincia add(Provincia provincia) {
        return createProvinciaUseCase.create(provincia);
    }
}
