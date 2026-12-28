package um.tesoreria.core.hexagonal.dependencias.localidad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.GetLocalidadesByProvinciaUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out.LocalidadRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetLocalidadesByProvinciaUseCaseImpl implements GetLocalidadesByProvinciaUseCase {

    private final LocalidadRepository repository;

    @Override
    public List<Localidad> getByProvincia(Integer facultadId, Integer provinciaId) {
        return repository.findAllByFacultadIdAndProvinciaId(facultadId, provinciaId);
    }
}
