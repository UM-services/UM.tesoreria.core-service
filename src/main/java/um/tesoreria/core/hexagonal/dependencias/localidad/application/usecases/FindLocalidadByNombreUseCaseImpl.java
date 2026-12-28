package um.tesoreria.core.hexagonal.dependencias.localidad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.FindLocalidadByNombreUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out.LocalidadRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindLocalidadByNombreUseCaseImpl implements FindLocalidadByNombreUseCase {

    private final LocalidadRepository repository;

    @Override
    public Optional<Localidad> findByNombre(Integer facultadId, Integer provinciaId, String nombre) {
        return repository.findByFacultadIdAndProvinciaIdAndNombre(facultadId, provinciaId, nombre);
    }
}
