package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.ExistsPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;

@Component
@RequiredArgsConstructor
public class ExistsPagosByChequeraUseCaseImpl implements ExistsPagosByChequeraUseCase {

    private final ChequeraPagoRepository repository;

    @Override
    public boolean existsByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.existsByChequera(facultadId, tipoChequeraId, chequeraSerieId);
    }

}
