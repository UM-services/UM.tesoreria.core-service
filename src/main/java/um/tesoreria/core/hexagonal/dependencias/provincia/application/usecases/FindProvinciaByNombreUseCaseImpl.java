package um.tesoreria.core.hexagonal.dependencias.provincia.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByNombreUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindProvinciaByNombreUseCaseImpl implements FindProvinciaByNombreUseCase {

    private final ProvinciaRepository repository;

    @Override
    public Optional<Provincia> findByNombre(Integer facultadId, String nombre) {
        return repository.findByFacultadIdAndNombre(facultadId, nombre);
    }
}
