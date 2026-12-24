package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception.ChequeraCuotaException;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllCuotasByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaReferenciaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FindAllCuotasByChequeraUseCaseImpl implements FindAllCuotasByChequeraUseCase {

    private final ChequeraCuotaRepository repository;
    private final ChequeraCuotaReferenciaGateway referenciaGateway;

    @Override
    public List<ChequeraCuota> findAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        Long chequeraId = referenciaGateway.findChequeraIdByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new ChequeraCuotaException(facultadId, tipoChequeraId, chequeraSerieId));
        List<ChequeraCuota> cuotas = repository.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        for (ChequeraCuota cuota : cuotas) {
            cuota.setChequeraId(chequeraId);
        }
        return cuotas;
    }
}
