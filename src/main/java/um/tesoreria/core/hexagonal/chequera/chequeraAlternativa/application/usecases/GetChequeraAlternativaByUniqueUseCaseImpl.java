package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.out.ChequeraAlternativaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetChequeraAlternativaByUniqueUseCaseImpl implements GetChequeraAlternativaByUniqueUseCase {
    private final ChequeraAlternativaRepository repository;

    @Override
    public Optional<ChequeraAlternativa> getChequeraAlternativaByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId) {
        return repository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaId(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId);
    }
}
