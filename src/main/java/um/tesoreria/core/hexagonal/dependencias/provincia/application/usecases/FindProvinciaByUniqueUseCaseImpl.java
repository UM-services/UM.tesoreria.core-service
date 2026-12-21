package um.tesoreria.core.hexagonal.dependencias.provincia.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByUniqueUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindProvinciaByUniqueUseCaseImpl implements FindProvinciaByUniqueUseCase {

    private final ProvinciaRepository repository;

    @Override
    public Optional<Provincia> findByUnique(Integer facultadId, Integer provinciaId) {
        return repository.findByFacultadIdAndProvinciaId(facultadId, provinciaId);
    }
}
