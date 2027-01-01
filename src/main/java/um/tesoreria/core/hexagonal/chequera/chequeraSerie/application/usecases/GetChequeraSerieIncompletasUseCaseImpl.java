package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraIncompleta;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieIncompletasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraIncompletaRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetChequeraSerieIncompletasUseCaseImpl implements GetChequeraSerieIncompletasUseCase {
    private final ChequeraIncompletaRepository repository;

    @Override
    public List<ChequeraIncompleta> getAllIncompletas(Integer lectivoId, Integer facultadId,
                                                      Integer geograficaId, Integer claseChequeraId) {
        return repository.findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraIdIn(lectivoId,
                facultadId, geograficaId, claseChequeraId);
    }
}
