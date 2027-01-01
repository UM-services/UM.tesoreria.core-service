package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByChequeraWithoutAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.out.ChequeraAlternativaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetChequeraAlternativaByChequeraWithoutAlternativaUseCaseImpl implements GetChequeraAlternativaByChequeraWithoutAlternativaUseCase {
    private final ChequeraAlternativaRepository repository;

    @Override
    public List<ChequeraAlternativa> getChequeraAlternativaByChequeraWithoutAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
    }
}
