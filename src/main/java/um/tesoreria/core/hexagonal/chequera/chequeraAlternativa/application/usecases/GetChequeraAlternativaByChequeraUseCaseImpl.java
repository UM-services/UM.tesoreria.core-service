package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.out.ChequeraAlternativaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetChequeraAlternativaByChequeraUseCaseImpl implements GetChequeraAlternativaByChequeraUseCase {
    private final ChequeraAlternativaRepository repository;

    @Override
    public List<ChequeraAlternativa> getChequeraAlternativaByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
        return repository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(facultadId, tipoChequeraId, chequeraSerieId, alternativaId);
    }
}
