package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.SaveAllChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.out.ChequeraAlternativaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SaveAllChequeraAlternativaUseCaseImpl implements SaveAllChequeraAlternativaUseCase {
    private final ChequeraAlternativaRepository repository;

    @Override
    public List<ChequeraAlternativa> saveAllChequeraAlternativa(List<ChequeraAlternativa> chequeraAlternativas) {
        return repository.saveAll(chequeraAlternativas);
    }
}
