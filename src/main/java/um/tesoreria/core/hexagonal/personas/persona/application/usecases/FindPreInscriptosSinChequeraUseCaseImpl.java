package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaPreInscripcionFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindPreInscriptosSinChequeraUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaChequeraGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaFacultadGateway;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class FindPreInscriptosSinChequeraUseCaseImpl implements FindPreInscriptosSinChequeraUseCase {

    private final PersonaFacultadGateway personaFacultadGateway;
    private final PersonaChequeraGateway personaChequeraGateway;
    private final PersonaKeyService personaKeyService;

    @Override
    public List<PersonaKey> findAllPreInscriptosSinChequera(Integer facultadId, Integer lectivoId,
            Integer geograficaId) {
        Map<String, PersonaPreInscripcionFacultad> preinscriptos = personaFacultadGateway
                .findPreInscriptos(facultadId, lectivoId, geograficaId)
                .stream().collect(Collectors.toMap(PersonaPreInscripcionFacultad::getPersonaKey, Function.identity(),
                        (preinscripto, replacement) -> preinscripto));
        // Elimina los que ya tengan chequera
        Map<String, PersonaPreInscripcionFacultad> pendientes = new HashMap<>();
        for (PersonaPreInscripcionFacultad preinscripto : preinscriptos.values()) {
            boolean add = true;
            var chequeraSerie = personaChequeraGateway
                    .findPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                            preinscripto.getPersonaId(), preinscripto.getDocumentoId(), facultadId, lectivoId - 1,
                            geograficaId);
            if (chequeraSerie.isPresent()) {
                log.debug("ChequeraSerie -> {}", chequeraSerie.get());
                add = false;
            } else {
                log.debug("Sin chequera");
            }
            // Agrega el alumno
            if (add) {
                pendientes.put(preinscripto.getPersonaKey(), preinscripto);
            }
        }
        return personaKeyService.findAllByUnifiedIn(new ArrayList<>(pendientes.keySet()),
                List.of("apellido", "nombre"));
    }
}
