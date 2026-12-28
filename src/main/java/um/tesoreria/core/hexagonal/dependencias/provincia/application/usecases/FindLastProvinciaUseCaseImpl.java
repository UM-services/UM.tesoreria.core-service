package um.tesoreria.core.hexagonal.dependencias.provincia.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindLastProvinciaUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindLastProvinciaUseCaseImpl implements FindLastProvinciaUseCase {

    private final ProvinciaRepository repository;

    @Override
    public Optional<Provincia> findLastByFacultadId(Integer facultadId) {
        return repository.findTopByFacultadId(facultadId);
    }
}
