package um.tesoreria.core.hexagonal.dependencias.localidad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.FindLocalidadByUniqueUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out.LocalidadRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindLocalidadByUniqueUseCaseImpl implements FindLocalidadByUniqueUseCase {

    private final LocalidadRepository repository;

    @Override
    public Optional<Localidad> findByUnique(Integer facultadId, Integer provinciaId, Integer localidadId) {
        return repository.findByFacultadIdAndProvinciaIdAndLocalidadId(facultadId, provinciaId, localidadId);
    }
}
