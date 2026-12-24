package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraAltaResumen;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSeriePoliticaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieAltaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetChequeraSeriePoliticaUseCaseImpl implements GetChequeraSeriePoliticaUseCase {

    private final ChequeraSerieRepository repository;
    private final ChequeraSerieAltaRepository altaRepository;

    @Override
    public List<ChequeraSerie> findPoliticaByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId) {
        return repository.findPoliticaByPersonaIdAndDocumentoId(personaId, documentoId);
    }

    @Override
    public List<ChequeraAltaResumen> findAllAltasResumenByLectivoId(Integer lectivoId) {
        return altaRepository.findAllResumenByLectivoId(lectivoId);
    }
}
