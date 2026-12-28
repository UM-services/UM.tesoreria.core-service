package um.tesoreria.core.hexagonal.dependencias.provincia.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByUniqueIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindProvinciaByUniqueIdUseCaseImpl implements FindProvinciaByUniqueIdUseCase {

    private final ProvinciaRepository repository;

    @Override
    public Optional<Provincia> findByUniqueId(Long uniqueId) {
        return repository.findByUniqueId(uniqueId);
    }
}
