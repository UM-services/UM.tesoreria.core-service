package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaCarrera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaLegajoFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaPlan;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PendienteChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindPendientesGradoUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaAcademicoGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaChequeraGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaFacultadGateway;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class FindPendientesGradoUseCaseImpl implements FindPendientesGradoUseCase {

    private final PersonaFacultadGateway personaFacultadGateway;
    private final PersonaChequeraGateway personaChequeraGateway;
    private final PersonaKeyService personaKeyService;
    private final PersonaAcademicoGateway personaAcademicoGateway;

    @Override
    public List<PendienteChequera> findPendientes(Integer facultadId, Integer lectivoId, Integer geograficaId,
                                                  Integer curso) {
        List<PersonaInscripcionFacultad> inscriptos = personaFacultadGateway
                .findInscriptosByCursoSinProvisoria(facultadId, lectivoId, geograficaId, curso);

        Map<String, PersonaInscripcionFacultad> pendientes = new LinkedHashMap<>();
        for (PersonaInscripcionFacultad inscripto : inscriptos) {
            if (tieneChequera(inscripto, facultadId, lectivoId, geograficaId)) {
                continue;
            }
            PersonaLegajoFacultad legajo = null;
            try {
                legajo = personaFacultadGateway.findLegajoByPersona(facultadId, inscripto.getPersonaId(),
                        inscripto.getDocumentoId());
            } catch (Exception e) {
                log.debug("Sin legajo para {}/{}: {}", inscripto.getPersonaId(), inscripto.getDocumentoId(),
                        e.getMessage());
            }
            if (legajo != null && legajo.getIntercambio() == 1) {
                continue;
            }
            pendientes.put(inscripto.getPersonaKey(), inscripto);
        }

        if (pendientes.isEmpty()) {
            return List.of();
        }

        List<PersonaKey> personas = personaKeyService.findAllByUnifiedIn(new ArrayList<>(pendientes.keySet()),
                List.of("apellido", "nombre"));
        Map<Integer, PersonaPlan> planes = personaAcademicoGateway.findPlanesByFacultadId(facultadId).stream()
                .collect(Collectors.toMap(PersonaPlan::getPlanId, Function.identity(), (a, b) -> a));
        Map<String, PersonaCarrera> carreras = personaAcademicoGateway.findCarrerasByFacultadId(facultadId).stream()
                .collect(Collectors.toMap(carrera -> carrera.getPlanId() + "." + carrera.getCarreraId(),
                        Function.identity(), (a, b) -> a));

        return personas.stream()
                .map(persona -> toPendiente(persona, pendientes, planes, carreras))
                .toList();
    }

    private PendienteChequera toPendiente(PersonaKey persona, Map<String, PersonaInscripcionFacultad> pendientes,
                                          Map<Integer, PersonaPlan> planes, Map<String, PersonaCarrera> carreras) {
        PersonaInscripcionFacultad inscripcion = pendientes.get(persona.getUnified());
        if (inscripcion == null) {
            inscripcion = pendientes.get(persona.getPersonaId() + "." + persona.getDocumentoId());
        }
        PersonaPlan plan = inscripcion == null ? null : planes.get(inscripcion.getPlanId());
        PersonaCarrera carrera = inscripcion == null ? null
                : carreras.get(inscripcion.getPlanId() + "." + inscripcion.getCarreraId());

        return PendienteChequera.builder()
                .personaId(persona.getPersonaId())
                .documentoId(persona.getDocumentoId())
                .apellido(persona.getApellido())
                .nombre(persona.getNombre())
                .apellidoNombre(persona.getApellidoNombre())
                .planId(inscripcion == null ? null : inscripcion.getPlanId())
                .planNombre(plan == null ? "" : plan.getNombre())
                .carreraId(inscripcion == null ? null : inscripcion.getCarreraId())
                .carreraNombre(carrera == null ? "" : carrera.getNombre())
                .curso(inscripcion == null ? null : inscripcion.getCurso())
                .observaciones(inscripcion == null ? "" : inscripcion.getObservaciones())
                .build();
    }

    private boolean tieneChequera(PersonaInscripcionFacultad inscripto, Integer facultadId, Integer lectivoId,
                                  Integer geograficaId) {
        if (Objects.equals(facultadId, 15)) {
            return personaChequeraGateway.findByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                    inscripto.getPersonaId(), inscripto.getDocumentoId(), facultadId, lectivoId, geograficaId)
                    .isPresent();
        }
        return personaChequeraGateway.findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                inscripto.getPersonaId(), inscripto.getDocumentoId(), facultadId, lectivoId, geograficaId)
                .isPresent();
    }

}
