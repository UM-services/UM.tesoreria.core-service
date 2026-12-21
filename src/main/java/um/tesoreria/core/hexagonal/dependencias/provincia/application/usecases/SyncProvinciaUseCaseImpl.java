package um.tesoreria.core.hexagonal.dependencias.provincia.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.provincia.application.exception.ProvinciaException;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.SyncProvinciaUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaFacultadClient;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaRepository;

@Component
@RequiredArgsConstructor
public class SyncProvinciaUseCaseImpl implements SyncProvinciaUseCase {

    private final ProvinciaRepository repository;
    private final ProvinciaFacultadClient client;

    @Override
    public void sync(Integer facultadId, Integer provinciaId) {
        if (repository.findByFacultadIdAndProvinciaId(facultadId, provinciaId).isPresent()) {
            return;
        }
        Provincia provincia = client.findByUnique(facultadId, provinciaId);
        if (provincia == null) {
            throw new ProvinciaException(facultadId, provinciaId);
        }
        provincia.setUniqueId(null);
        repository.save(provincia);
    }
}
