package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoPlanilla;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosPlanillaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FindPagosPlanillaUseCaseImpl implements FindPagosPlanillaUseCase {

    private final ChequeraPagoRepository repository;

    @Override
    public List<ChequeraPagoPlanilla> findPlanilla(Integer facultadId, Integer tipoChequeraId, Integer lectivoId,
                                                   Integer geograficaId) {
        return repository.findPlanilla(facultadId, tipoChequeraId, lectivoId, geograficaId);
    }

}
