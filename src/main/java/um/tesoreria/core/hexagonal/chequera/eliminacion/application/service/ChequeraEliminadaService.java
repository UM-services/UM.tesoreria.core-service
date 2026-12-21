package um.tesoreria.core.hexagonal.chequera.eliminacion.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception.ChequeraEliminadaException;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.model.ChequeraEliminada;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.CreateChequeraEliminadaUseCase;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.GetChequeraEliminadaByUniqueUseCase;

@Service
@RequiredArgsConstructor
public class ChequeraEliminadaService {

    private final GetChequeraEliminadaByUniqueUseCase getChequeraEliminadaByUniqueUseCase;
    private final CreateChequeraEliminadaUseCase createChequeraEliminadaUseCase;

    public ChequeraEliminada findByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getChequeraEliminadaByUniqueUseCase.findByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new ChequeraEliminadaException(facultadId, tipoChequeraId, chequeraSerieId));
    }

    public ChequeraEliminada add(ChequeraEliminada chequeraEliminada) {
        return createChequeraEliminadaUseCase.createChequeraEliminada(chequeraEliminada);
    }

}
