package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieOrden;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieSpecialQueriesUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieGateway;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetChequeraSerieSpecialQueriesUseCaseImpl implements GetChequeraSerieSpecialQueriesUseCase {

    private final ChequeraSerieRepository repository;
    private final ChequeraSerieGateway gateway;

    @Override
    public Optional<ChequeraSerie> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId,
            Integer tipoChequeraId) {
        return repository.findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraId(
                personaId, documentoId, facultadId, lectivoId, geograficaId, tipoChequeraId);
    }

    @Override
    public Optional<ChequeraSerie> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return repository.findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                personaId, documentoId, facultadId, lectivoId, geograficaId);
    }

    @Override
    public Optional<ChequeraSerie> findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId) {
        List<Integer> tipoChequeraIds = gateway.findTipoChequeraIdsByClaseChequera(2);
        return repository.findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraIdIn(
                personaId, documentoId, facultadId, lectivoId, geograficaId, tipoChequeraIds);
    }

    @Override
    public Optional<ChequeraSerie> findPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId) {
        List<Integer> tipoChequeraIds = gateway.findTipoChequeraIdsByClaseChequera(1);
        return repository.findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraIdIn(
                personaId, documentoId, facultadId, lectivoId, geograficaId, tipoChequeraIds);
    }

    @Override
    public Optional<ChequeraSerie> findLastPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadId(
            BigDecimal personaId, Integer documentoId, Integer facultadId) {
        List<Integer> tipoChequeraIds = gateway.findTipoChequeraIdsByClaseChequera(1);

        List<ChequeraSerie> chequeras = repository.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndTipoChequeraIdIn(
                personaId,
                documentoId,
                facultadId,
                tipoChequeraIds,
                ChequeraSerieOrden.LECTIVO_Y_CHEQUERA_SERIE_DESC
        );

        List<Long> chequeraIds = chequeras.stream().map(ChequeraSerie::getChequeraId).toList();
        List<Long> bajas = gateway.findBajaChequeraIds(chequeraIds);

        return chequeras.stream()
                .filter(chequera -> !bajas.contains(chequera.getChequeraId()))
                .findFirst();
    }
}
