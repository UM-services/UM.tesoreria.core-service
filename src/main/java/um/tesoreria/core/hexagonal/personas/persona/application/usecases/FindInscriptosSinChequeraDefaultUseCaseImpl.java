package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaCarreraChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaLegajoFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindInscriptosSinChequeraDefaultUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaAcademicoGateway;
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
public class FindInscriptosSinChequeraDefaultUseCaseImpl implements FindInscriptosSinChequeraDefaultUseCase {

    private final PersonaFacultadGateway personaFacultadGateway;
    private final PersonaAcademicoGateway personaAcademicoGateway;
    private final PersonaChequeraGateway personaChequeraGateway;
    private final PersonaKeyService personaKeyService;

    @Override
    public List<PersonaKey> findAllInscriptosSinChequeraDefault(Integer facultadId, Integer lectivoId,
            Integer geograficaId, Integer claseChequeraId, Integer curso) {
        Map<String, PersonaInscripcionFacultad> inscriptos = personaFacultadGateway
                .findInscriptosByCursoSinProvisoria(facultadId, lectivoId, geograficaId, curso)
                .stream().collect(Collectors.toMap(PersonaInscripcionFacultad::getPersonaKey, Function.identity(),
                        (inscripto, replacemente) -> inscripto));
        Map<String, PersonaCarreraChequera> tipos = personaAcademicoGateway
                .findCarreraChequeraByCurso(facultadId, lectivoId, geograficaId, claseChequeraId, curso)
                .stream().collect(Collectors.toMap(PersonaCarreraChequera::getCarreraKey, Function.identity(),
                        (tipo, replacement) -> tipo));
        // Elimina los que ya tengan chequera
        Map<String, PersonaInscripcionFacultad> pendientes = new HashMap<>();
        for (PersonaInscripcionFacultad inscripto : inscriptos.values()) {
            PersonaCarreraChequera carreraChequera = null;
            if (!tipos.containsKey(facultadId + "." + inscripto.getPlanId() + "." + inscripto.getCarreraId())) {
                continue;
            }
            carreraChequera = tipos.get(facultadId + "." + inscripto.getPlanId() + "." + inscripto.getCarreraId());
            boolean add = true;
            var chequeraSerie = personaChequeraGateway
                    .findByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraId(
                            inscripto.getPersonaId(), inscripto.getDocumentoId(), facultadId, lectivoId,
                            geograficaId, carreraChequera.getTipoChequeraId());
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
