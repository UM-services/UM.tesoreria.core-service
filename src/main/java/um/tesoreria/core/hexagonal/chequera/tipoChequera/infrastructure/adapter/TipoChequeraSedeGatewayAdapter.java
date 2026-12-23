package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByFacultadUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out.TipoChequeraSedeGateway;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TipoChequeraSedeGatewayAdapter implements TipoChequeraSedeGateway {

    private final GetChequeraSerieByFacultadUseCase getByFacultadUseCase;
    private final GetChequeraSerieByPersonaUseCase getByPersonaUseCase;

    @Override
    public List<Integer> findTipoChequeraIdsByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId,
                                                                                   Integer facultadId,
                                                                                   Integer geograficaId) {
        return getByFacultadUseCase.getAllByLectivoAndFacultadAndGeografica(lectivoId, facultadId, geograficaId)
                .stream().map(serie -> serie.getTipoChequeraId()).distinct().toList();
    }

    @Override
    public List<Integer> findTipoChequeraIdsByLectivoIdAndFacultadId(Integer lectivoId, Integer facultadId) {
        return getByFacultadUseCase.getAllByLectivoAndFacultad(lectivoId, facultadId)
                .stream().map(serie -> serie.getTipoChequeraId()).distinct().toList();
    }

    @Override
    public List<Integer> findTipoChequeraIdsByPersonaIdAndDocumentoIdAndLectivoIdAndFacultadId(
            BigDecimal personaId, Integer documentoId, Integer lectivoId, Integer facultadId) {
        return getByPersonaUseCase.getAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                        personaId, documentoId, facultadId, lectivoId)
                .stream().map(serie -> serie.getTipoChequeraId()).distinct().toList();
    }

    @Override
    public List<Integer> findTipoChequeraIdsByGeograficaIdAndFacultadIdInAndLectivoIdIn(
            Integer geograficaId, List<Integer> facultadIds, List<Integer> lectivoIds) {
        return getByFacultadUseCase.getAllByGeograficaAndFacultadsAndLectivos(geograficaId, facultadIds, lectivoIds)
                .stream().map(serie -> serie.getTipoChequeraId()).distinct().toList();
    }
}
