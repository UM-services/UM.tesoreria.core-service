package um.tesoreria.core.hexagonal.dependencias.localidad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.CreateLocalidadUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out.LocalidadRepository;

@Component
@RequiredArgsConstructor
public class CreateLocalidadUseCaseImpl implements CreateLocalidadUseCase {

    private final LocalidadRepository repository;

    @Override
    public Localidad create(Localidad localidad) {
        return repository.save(localidad);
    }
}
