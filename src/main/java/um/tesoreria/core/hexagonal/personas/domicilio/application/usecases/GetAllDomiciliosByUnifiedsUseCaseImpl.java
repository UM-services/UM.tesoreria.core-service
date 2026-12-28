package um.tesoreria.core.hexagonal.personas.domicilio.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.DomicilioKey;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetAllDomiciliosByUnifiedsUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioKeyRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllDomiciliosByUnifiedsUseCaseImpl implements GetAllDomiciliosByUnifiedsUseCase {

    private final DomicilioKeyRepository repository;

    @Override
    public List<DomicilioKey> getAllByUnifieds(List<String> unifieds) {
        return repository.findAllByUnifiedIn(unifieds);
    }
}
