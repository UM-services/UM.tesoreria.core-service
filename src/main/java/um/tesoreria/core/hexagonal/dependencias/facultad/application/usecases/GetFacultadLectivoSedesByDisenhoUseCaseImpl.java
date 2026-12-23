package um.tesoreria.core.hexagonal.dependencias.facultad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivoSede;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadLectivoSedesByDisenhoUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out.FacultadLectivoSedeRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetFacultadLectivoSedesByDisenhoUseCaseImpl implements GetFacultadLectivoSedesByDisenhoUseCase {

    private final FacultadLectivoSedeRepository repository;

    @Override
    public List<FacultadLectivoSede> getByDisenho(Integer lectivoId, Integer geograficaId) {
        if (geograficaId == null || geograficaId == 0) {
            return repository.findAllByLectivoId(lectivoId);
        }
        return repository.findAllByLectivoIdAndGeograficaId(lectivoId, geograficaId);
    }
}
