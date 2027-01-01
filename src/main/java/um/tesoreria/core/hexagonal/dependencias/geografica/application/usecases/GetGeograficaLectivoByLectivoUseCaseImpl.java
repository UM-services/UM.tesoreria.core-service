package um.tesoreria.core.hexagonal.dependencias.geografica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.GeograficaLectivo;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaLectivoByLectivoUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.out.GeograficaLectivoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetGeograficaLectivoByLectivoUseCaseImpl implements GetGeograficaLectivoByLectivoUseCase {

    private final GeograficaLectivoRepository repository;

    @Override
    public List<GeograficaLectivo> getByLectivoId(Integer lectivoId) {
        return repository.findAllByLectivoId(lectivoId);
    }
}
