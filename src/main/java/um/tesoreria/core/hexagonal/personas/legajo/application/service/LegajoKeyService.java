package um.tesoreria.core.hexagonal.personas.legajo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.personas.legajo.domain.model.LegajoKey;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in.LegajoKeyUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.out.LegajoKeyRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LegajoKeyService implements LegajoKeyUseCase {

    private final LegajoKeyRepository repository;

    @Override
    public List<LegajoKey> findAllByUnifiedIn(List<String> keys) {
        return repository.findAllByUnifiedIn(keys);
    }

    @Override
    public List<LegajoKey> findAllByFacultadIdAndUnifiedIn(Integer facultadId, List<String> keys) {
        return repository.findAllByFacultadIdAndUnifiedIn(facultadId, keys);
    }
}
