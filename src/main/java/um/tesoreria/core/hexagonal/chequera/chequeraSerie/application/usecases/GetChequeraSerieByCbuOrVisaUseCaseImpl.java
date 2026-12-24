package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraKey;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByCbuOrVisaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraKeyRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieGateway;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetChequeraSerieByCbuOrVisaUseCaseImpl implements GetChequeraSerieByCbuOrVisaUseCase {

    private final ChequeraSerieGateway gateway;
    private final ChequeraKeyRepository chequeraKeyRepository;

    @Override
    public List<ChequeraKey> getAllByCbu(String cbu, Integer debitoTipoId) {
        return chequeraKeyRepository.findAllByChequeraKeyInOrderByLectivoIdDesc(
                gateway.findChequeraKeysByCbu(cbu, debitoTipoId));
    }

    @Override
    public List<ChequeraKey> getAllByVisa(String numeroTarjeta, Integer debitoTipoId) {
        return chequeraKeyRepository.findAllByChequeraKeyInOrderByLectivoIdDesc(
                gateway.findChequeraKeysByVisa(numeroTarjeta, debitoTipoId));
    }
}
