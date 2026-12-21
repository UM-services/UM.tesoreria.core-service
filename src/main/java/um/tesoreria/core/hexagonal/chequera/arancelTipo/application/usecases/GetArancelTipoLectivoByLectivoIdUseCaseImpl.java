package um.tesoreria.core.hexagonal.chequera.arancelTipo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.model.ArancelTipoLectivo;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoLectivoByLectivoIdUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.out.ArancelTipoLectivoRepository;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetArancelTipoLectivoByLectivoIdUseCaseImpl implements GetArancelTipoLectivoByLectivoIdUseCase {

    private final ArancelTipoLectivoRepository repository;

    @Override
    public List<ArancelTipoLectivo> findAllByLectivoId(Integer lectivoId) {
        Integer[] lectivoIds = {lectivoId, lectivoId - 1};
        return repository.findAllByLectivoIdIn(Arrays.asList(lectivoIds));
    }

}
