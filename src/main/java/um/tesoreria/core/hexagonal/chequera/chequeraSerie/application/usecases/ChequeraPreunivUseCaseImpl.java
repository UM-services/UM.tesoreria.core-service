package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraPreuniv;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.ChequeraPreunivUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraPreunivRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ChequeraPreunivUseCaseImpl implements ChequeraPreunivUseCase {
    private final ChequeraPreunivRepository repository;

    @Override
    public List<ChequeraPreuniv> findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonakeyIn(
            Integer facultadId, Integer lectivoId, Integer geograficaId, List<String> keys) {
        return repository.findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonaKeyIn(facultadId,
                lectivoId, geograficaId, keys);
    }

    @Override
    public List<ChequeraPreuniv> findAllByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId) {
        return repository.findAllByFacultadIdAndLectivoId(facultadId, lectivoId);
    }
}
