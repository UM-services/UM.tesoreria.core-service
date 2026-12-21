package um.tesoreria.core.hexagonal.personas.postal.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.personas.postal.application.exception.PostalException;
import um.tesoreria.core.hexagonal.personas.postal.domain.model.Postal;
import um.tesoreria.core.hexagonal.personas.postal.domain.ports.in.PostalUseCase;
import um.tesoreria.core.hexagonal.personas.postal.domain.ports.out.PostalRepository;

@Service
@RequiredArgsConstructor
public class PostalService implements PostalUseCase {

    private final PostalRepository repository;

    @Override
    public Postal findByCodigopostal(Integer codigopostal) {
        return repository.findByCodigopostal(codigopostal)
                .orElseThrow(() -> new PostalException(codigopostal));
    }

}
