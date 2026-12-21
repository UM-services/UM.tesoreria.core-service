package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieLectivoIdsByPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetChequeraSerieLectivoIdsByPersonaUseCaseImpl implements GetChequeraSerieLectivoIdsByPersonaUseCase {

    private final ChequeraSerieRepository repository;

    @Override
    public List<Integer> findAllLectivoIdsByPersona(BigDecimal personaId, Integer documentoId) {
        return repository.findAllByPersonaIdAndDocumentoId(personaId, documentoId, null).stream()
                .map(ChequeraSerie::getLectivoId)
                .toList();
    }

}
