package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindCuotaKeysBySeriesUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class FindCuotaKeysBySeriesUseCaseImpl implements FindCuotaKeysBySeriesUseCase {

    private final ChequeraPagoRepository repository;

    @Override
    public Set<String> findCuotaKeysBySeries(Integer facultadId, Integer tipoChequeraId,
                                             List<Long> chequeraSerieIds) {
        return repository.findCuotaKeysBySeries(facultadId, tipoChequeraId, chequeraSerieIds);
    }
}
