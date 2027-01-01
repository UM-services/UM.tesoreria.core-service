package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.PersonaKeyQueryUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaKeyRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PersonaKeyQueryUseCaseImpl implements PersonaKeyQueryUseCase {
    private final PersonaKeyRepository repository;

    @Override
    public List<PersonaKey> findAllByUnifiedIn(List<String> keys, List<String> sortProperties) {
        return repository.findAllByUnifiedIn(keys, sortProperties);
    }
}
