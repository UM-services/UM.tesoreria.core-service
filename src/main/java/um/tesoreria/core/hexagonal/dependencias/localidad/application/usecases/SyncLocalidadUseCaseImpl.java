package um.tesoreria.core.hexagonal.dependencias.localidad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.localidad.application.exception.LocalidadException;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.SyncLocalidadUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out.LocalidadFacultadClient;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out.LocalidadRepository;

@Component
@RequiredArgsConstructor
public class SyncLocalidadUseCaseImpl implements SyncLocalidadUseCase {

    private final LocalidadRepository repository;
    private final LocalidadFacultadClient client;

    @Override
    public void sync(Integer facultadId, Integer provinciaId, Integer localidadId) {
        if (repository.findByFacultadIdAndProvinciaIdAndLocalidadId(facultadId, provinciaId, localidadId).isPresent()) {
            return;
        }
        Localidad localidad = client.findByUnique(facultadId, provinciaId, localidadId);
        if (localidad == null) {
            throw new LocalidadException(facultadId, provinciaId, localidadId);
        }
        localidad.setUniqueId(null);
        repository.save(localidad);
    }
}
