package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSeriePoliticaUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaAltaResumen;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSerie;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaSerieGateway;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PoliticaArancelariaSerieGatewayAdapter implements PoliticaArancelariaSerieGateway {

    private final GetChequeraSeriePoliticaUseCase getChequeraSeriePoliticaUseCase;
    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;

    @Override
    public List<PoliticaArancelariaSerie> findPoliticaByPersonaIdAndDocumentoId(BigDecimal personaId,
                                                                                Integer documentoId) {
        return getChequeraSeriePoliticaUseCase
                .findPoliticaByPersonaIdAndDocumentoId(personaId, documentoId)
                .stream().map(this::toLocal).toList();
    }

    @Override
    public Optional<PoliticaArancelariaSerie> findByUnique(Integer facultadId, Integer tipoChequeraId,
                                                           Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase
                .getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(this::toLocal);
    }

    @Override
    public List<PoliticaArancelariaAltaResumen> findAllAltasResumenByLectivoId(Integer lectivoId) {
        return getChequeraSeriePoliticaUseCase.findAllAltasResumenByLectivoId(lectivoId).stream()
                .map(alta -> PoliticaArancelariaAltaResumen.builder()
                        .chequeraId(alta.getChequeraId())
                        .personaId(alta.getPersonaId())
                        .documentoId(alta.getDocumentoId())
                        .facultadId(alta.getFacultadId())
                        .tipoChequeraId(alta.getTipoChequeraId())
                        .chequeraSerieId(alta.getChequeraSerieId())
                        .alternativaId(alta.getAlternativaId())
                        .lectivoId(alta.getLectivoId())
                        .geograficaId(alta.getGeograficaId())
                        .build())
                .toList();
    }

    private PoliticaArancelariaSerie toLocal(
            um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie serie) {
        return PoliticaArancelariaSerie.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(serie.getFacultadId())
                .tipoChequeraId(serie.getTipoChequeraId())
                .chequeraSerieId(serie.getChequeraSerieId())
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .lectivoId(serie.getLectivoId())
                .arancelTipoId(serie.getArancelTipoId())
                .alternativaId(serie.getAlternativaId())
                .geograficaId(serie.getGeograficaId())
                .becaPorcentaje(serie.getBecaPorcentaje())
                .build();
    }
}
