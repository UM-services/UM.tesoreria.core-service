package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraKey;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByCbuOrVisaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraKeyRepository;
import um.tesoreria.core.hexagonal.cobranza.debito.application.service.DebitoService;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetChequeraSerieByCbuOrVisaUseCaseImpl implements GetChequeraSerieByCbuOrVisaUseCase {

    private final DebitoService debitoService;
    private final ChequeraKeyRepository chequeraKeyRepository;

    @Override
    public List<ChequeraKey> getAllByCbu(String cbu, Integer debitoTipoId) {
        return chequeraKeyRepository.findAllByChequeraKeyInOrderByLectivoIdDesc(
                debitoService.findAllByCbu(cbu, debitoTipoId).stream().map(Debito::chequeraKey)
                        .collect(Collectors.toList()));
    }

    @Override
    public List<ChequeraKey> getAllByVisa(String numeroTarjeta, Integer debitoTipoId) {
        return chequeraKeyRepository.findAllByChequeraKeyInOrderByLectivoIdDesc(
                debitoService.findAllByVisa(numeroTarjeta, debitoTipoId).stream().map(Debito::chequeraKey)
                        .collect(Collectors.toList()));
    }
}
