package um.tesoreria.core.hexagonal.dependencias.provincia.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.GetProvinciasByFacultadIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetProvinciasByFacultadIdUseCaseImpl implements GetProvinciasByFacultadIdUseCase {

    private final ProvinciaRepository repository;

    @Override
    public List<Provincia> getByFacultadId(Integer facultadId) {
        return repository.findAllByFacultadId(facultadId);
    }
}
