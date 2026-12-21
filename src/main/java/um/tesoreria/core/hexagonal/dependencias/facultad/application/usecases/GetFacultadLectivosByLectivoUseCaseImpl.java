package um.tesoreria.core.hexagonal.dependencias.facultad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivo;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadLectivosByLectivoUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out.FacultadLectivoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetFacultadLectivosByLectivoUseCaseImpl implements GetFacultadLectivosByLectivoUseCase {

    private static final List<Integer> FACULTADES = List.of(1, 2, 3, 4, 5, 6, 14, 15);

    private final FacultadLectivoRepository repository;

    @Override
    public List<FacultadLectivo> getByLectivoId(Integer lectivoId) {
        return repository.findAllByLectivoIdAndFacultadIdIn(lectivoId, FACULTADES);
    }
}
