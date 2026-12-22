package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception.ChequeraCuotaException;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaReferenciaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetChequeraCuotaByUniqueUseCaseImpl implements GetChequeraCuotaByUniqueUseCase {

    private final ChequeraCuotaRepository repository;
    private final ChequeraCuotaReferenciaGateway referenciaGateway;

    @Override
    public Optional<ChequeraCuota> getChequeraCuotaByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId) {
        log.debug("\n\nProcessing GetChequeraCuotaByUniqueUseCaseImpl.getChequeraCuotaByUnique\n\n");
        Optional<ChequeraCuota> optionalCuota = repository.findByUnique(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId);
        if (optionalCuota.isPresent()) {
            ChequeraCuota chequeraCuota = optionalCuota.get();
            log.debug("ChequeraCuota: {}", chequeraCuota.jsonify());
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
