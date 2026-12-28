package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieAltaFullService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieAltaService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieAlta;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieAltaFull;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieAltasUseCase;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetChequeraSerieAltasUseCaseImpl implements GetChequeraSerieAltasUseCase {

    private final ChequeraSerieAltaService chequeraSerieAltaService;
    private final ChequeraSerieAltaFullService chequeraSerieAltaFullService;

    @Override
    public List<ChequeraSerieAlta> getAllAltas(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        return chequeraSerieAltaService.findAllByLectivoIdAndFacultadIdAndGeograficaId(
                lectivoId, facultadId, geograficaId);
    }

    @Override
    public List<ChequeraSerieAltaFull> getAllAltasFull(Integer lectivoId, Integer facultadId, Integer geograficaId,
                                                       Integer tipoChequeraId, OffsetDateTime fechaDesdePrimerVencimiento) {
        return chequeraSerieAltaFullService.findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraId(
                lectivoId, facultadId, geograficaId, tipoChequeraId, fechaDesdePrimerVencimiento);
    }
}
