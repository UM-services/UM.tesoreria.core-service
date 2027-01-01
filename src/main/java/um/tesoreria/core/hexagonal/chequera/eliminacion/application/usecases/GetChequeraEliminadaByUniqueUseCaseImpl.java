package um.tesoreria.core.hexagonal.chequera.eliminacion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.model.ChequeraEliminada;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.GetChequeraEliminadaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.out.ChequeraEliminadaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetChequeraEliminadaByUniqueUseCaseImpl implements GetChequeraEliminadaByUniqueUseCase {

    private final ChequeraEliminadaRepository repository;

    @Override
    public Optional<ChequeraEliminada> findByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
    }

}
