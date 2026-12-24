package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindChequeraCuotasPoliticaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindChequeraCuotasPoliticaUseCaseImpl implements FindChequeraCuotasPoliticaUseCase {

    private final ChequeraCuotaRepository repository;

    @Override
    public List<ChequeraCuota> findAllPoliticaBySeries(Integer facultadId, Integer tipoChequeraId,
                                                       List<Long> chequeraSerieIds, Integer alternativaId) {
        return repository.findAllPoliticaBySeries(facultadId, tipoChequeraId, chequeraSerieIds, alternativaId);
    }

    @Override
    public Optional<ChequeraCuota> findByChequeraCuotaIdForUpdate(Long chequeraCuotaId) {
        return repository.findByChequeraCuotaIdForUpdate(chequeraCuotaId);
    }
}
