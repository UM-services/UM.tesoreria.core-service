package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception.ChequeraCuotaException;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetOneActivaImpagaPreviaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaReferenciaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetOneActivaImpagaPreviaUseCaseImpl implements GetOneActivaImpagaPreviaUseCase {

    private final ChequeraCuotaRepository repository;
    private final ChequeraCuotaReferenciaGateway referenciaGateway;

    @Override
    public Optional<ChequeraCuota> getOneActivaImpagaPrevia(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, OffsetDateTime referencia) {
        Optional<ChequeraCuota> optionalCuota = repository.findOneActivaImpagaPrevia(facultadId, tipoChequeraId, chequeraSerieId, alternativaId, referencia);
        if (optionalCuota.isPresent()) {
            ChequeraCuota chequeraCuota = optionalCuota.get();
            if (chequeraCuota.getChequeraId() == null) {
                Long chequeraId = referenciaGateway.findChequeraIdByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                        .orElseThrow(() -> new ChequeraCuotaException(facultadId, tipoChequeraId, chequeraSerieId));
                chequeraCuota.setChequeraId(chequeraId);
                chequeraCuota = repository.save(chequeraCuota);
            }
            return Optional.of(chequeraCuota);
        }
        return Optional.empty();
    }
}
