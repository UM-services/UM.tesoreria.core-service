package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieAltaFull;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieAltaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.CuotaActivaImpagaLookupPort;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service("chequeraSerieAltaFullService")
@Slf4j
@RequiredArgsConstructor
public class ChequeraSerieAltaFullService {

    private final ChequeraSerieAltaRepository repository;
    private final ObjectProvider<CuotaActivaImpagaLookupPort> cuotaLookupProvider;

    public List<ChequeraSerieAltaFull> findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraId(
            Integer lectivoId, Integer facultadId, Integer geograficaId, Integer tipoChequeraId,
            OffsetDateTime fechaDesdePrimerVencimiento) {
        List<ChequeraSerieAltaFull> chequeras = new ArrayList<>();
        for (ChequeraSerieAltaFull alta : repository
                .findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraId(
                        lectivoId, facultadId, geograficaId, tipoChequeraId)) {
            log.debug("Persona -> {}, {}", alta.getPersonaApellidoNombre(), alta.getPersonaId());
            if (cuotaLookupProvider.getObject().existsActivaImpagaPrevia(alta.getFacultadId(), alta.getTipoChequeraId(),
                    alta.getChequeraSerieId(), alta.getAlternativaId(), fechaDesdePrimerVencimiento)) {
                chequeras.add(alta);
            }
        }
        return chequeras;
    }
}
