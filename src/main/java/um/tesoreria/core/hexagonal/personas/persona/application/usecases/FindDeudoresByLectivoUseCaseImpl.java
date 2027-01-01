package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindDeudoresByLectivoUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaChequeraGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaCuotaGateway;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FindDeudoresByLectivoUseCaseImpl implements FindDeudoresByLectivoUseCase {

    private final PersonaChequeraGateway chequeraGateway;
    private final PersonaCuotaGateway cuotaGateway;
    private final PersonaKeyService personaKeyService;

    @Override
    public List<PersonaKey> findAllDeudorByLectivoId(Integer facultadId, Integer lectivoId, Integer geograficaId,
            Integer cuotas) {
        List<String> unifieds = new ArrayList<>();
        for (PersonaChequeraSerie serie : chequeraGateway.findAllByLectivoIdAndFacultadIdAndGeograficaId(lectivoId,
                facultadId, geograficaId)) {
            if (cuotas <= cuotaGateway.findAllDebidas(facultadId, serie.getTipoChequeraId(),
                    serie.getChequeraSerieId(), serie.getAlternativaId(), OffsetDateTime.now()).size()) {
                unifieds.add(serie.getPersonaKey());
            }
        }
        return personaKeyService.findAllByUnifiedIn(unifieds, List.of("apellido", "nombre"));
    }
}
