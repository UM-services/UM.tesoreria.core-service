package um.tesoreria.core.hexagonal.dependencias.localidad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.FindLastLocalidadUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out.LocalidadRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindLastLocalidadUseCaseImpl implements FindLastLocalidadUseCase {

    private final LocalidadRepository repository;

    @Override
    public Optional<Localidad> findLast(Integer facultadId, Integer provinciaId) {
        return repository.findTopByFacultadIdAndProvinciaId(facultadId, provinciaId);
    }
}
