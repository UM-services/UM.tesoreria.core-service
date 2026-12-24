package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception.ChequeraCuotaException;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaReferenciaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetChequeraCuotaByIdUseCaseImpl implements GetChequeraCuotaByIdUseCase {

    private final ChequeraCuotaRepository repository;
    private final ChequeraCuotaReferenciaGateway referenciaGateway;

    @Override
    public Optional<ChequeraCuota> getChequeraCuotaById(Long chequeraCuotaId) {
        Optional<ChequeraCuota> optionalCuota = repository.findByChequeraCuotaId(chequeraCuotaId);
        if (optionalCuota.isPresent()) {
            ChequeraCuota chequeraCuota = optionalCuota.get();
            if (chequeraCuota.getChequeraId() == null) {
                Integer facultadId = chequeraCuota.getFacultadId();
                Integer tipoChequeraId = chequeraCuota.getTipoChequeraId();
                Long chequeraSerieId = chequeraCuota.getChequeraSerieId();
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
