package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaLegajoFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindInscriptosSinChequeraUseCase;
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
public class FindInscriptosSinChequeraUseCaseImpl implements FindInscriptosSinChequeraUseCase {

    private final PersonaFacultadGateway personaFacultadGateway;
    private final PersonaChequeraGateway personaChequeraGateway;
    private final PersonaKeyService personaKeyService;

    @Override
    public List<PersonaKey> findAllInscriptosSinChequera(Integer facultadId, Integer lectivoId, Integer geograficaId, Integer curso) {
        Map<String, PersonaInscripcionFacultad> inscriptos = personaFacultadGateway
                .findInscriptosByCursoSinProvisoria(facultadId, lectivoId, geograficaId, curso)
                .stream().collect(Collectors.toMap(PersonaInscripcionFacultad::getPersonaKey, Function.identity(),
                        (inscripto, replacement) -> inscripto));
        // Elimina los que ya tengan chequera
        Map<String, PersonaInscripcionFacultad> pendientes = new HashMap<>();
        for (PersonaInscripcionFacultad inscripto : inscriptos.values()) {
            boolean add = true;
            var chequeraSerie = facultadId == 15
                    ? personaChequeraGateway.findByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                            inscripto.getPersonaId(), inscripto.getDocumentoId(), facultadId, lectivoId,
                            geograficaId)
                    : personaChequeraGateway.findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                            inscripto.getPersonaId(), inscripto.getDocumentoId(), facultadId, lectivoId,
                            geograficaId);
            if (chequeraSerie.isPresent()) {
                add = false;
            } else {
                log.debug("Sin chequera");
            }
            // Verifica los alumnos de intercambio
            if (add) {
                try {
                    PersonaLegajoFacultad legajo = personaFacultadGateway
                            .findLegajoByPersona(facultadId, inscripto.getPersonaId(), inscripto.getDocumentoId());
                    if (legajo != null && legajo.getIntercambio() == 1) {
                        add = false;
                    }
                } catch (Exception e) {
                    log.debug("Sin legajo");
                }
            }
            // Agrega el alumno
            if (add) {
                pendientes.put(inscripto.getPersonaKey(), inscripto);
            }
        }
        return personaKeyService.findAllByUnifiedIn(new ArrayList<>(pendientes.keySet()),
                List.of("apellido", "nombre"));
    }
}
