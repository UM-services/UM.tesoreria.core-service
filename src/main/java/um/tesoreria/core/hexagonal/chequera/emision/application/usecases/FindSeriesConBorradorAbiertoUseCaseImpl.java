package um.tesoreria.core.hexagonal.chequera.emision.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.FindSeriesConBorradorAbiertoUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.BorradorChequeraRepository;

import java.util.Collection;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class FindSeriesConBorradorAbiertoUseCaseImpl implements FindSeriesConBorradorAbiertoUseCase {

    private final BorradorChequeraRepository repository;

    @Override
    public Set<Long> findSeriesConBorradorAbierto(Integer facultadId, Collection<Long> chequeraSerieIds) {
        return repository.findSeriesConBorradorAbierto(facultadId, chequeraSerieIds);
    }
}
