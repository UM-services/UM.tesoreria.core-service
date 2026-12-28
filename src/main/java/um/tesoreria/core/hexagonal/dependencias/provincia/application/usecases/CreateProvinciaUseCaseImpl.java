package um.tesoreria.core.hexagonal.dependencias.provincia.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.CreateProvinciaUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaRepository;

@Component
@RequiredArgsConstructor
public class CreateProvinciaUseCaseImpl implements CreateProvinciaUseCase {

    private final ProvinciaRepository repository;

    @Override
    public Provincia create(Provincia provincia) {
        return repository.save(provincia);
    }
}
