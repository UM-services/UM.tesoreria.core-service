package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.extern.consumer.InscripcionFacultadConsumer;
import um.tesoreria.core.extern.consumer.LegajoFacultadConsumer;
import um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model.InscripcionFacultad;
import um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model.LegajoFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PendienteChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindPendientesGradoUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import um.tesoreria.core.hexagonal.academico.carrera.application.service.CarreraService;
import um.tesoreria.core.hexagonal.academico.plan.application.service.PlanService;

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

    private final InscripcionFacultadConsumer inscripcionFacultadConsumer;
    private final LegajoFacultadConsumer legajoFacultadConsumer;
    private final ChequeraSerieService chequeraSerieService;
    private final PersonaKeyService personaKeyService;
    private final PlanService planService;
    private final CarreraService carreraService;

    @Override
    public List<PendienteChequera> findPendientes(Integer facultadId, Integer lectivoId, Integer geograficaId,
                                                  Integer curso) {
        List<InscripcionFacultad> inscriptos = inscripcionFacultadConsumer
                .findAllByCursoSinProvisoria(facultadId, lectivoId, geograficaId, curso);

        Map<String, InscripcionFacultad> pendientes = new LinkedHashMap<>();
        for (InscripcionFacultad inscripto : inscriptos) {
            if (tieneChequera(inscripto, facultadId, lectivoId, geograficaId)) {
                continue;
            }
            LegajoFacultad legajo = null;
            try {
                legajo = legajoFacultadConsumer.findByPersona(facultadId, inscripto.getPersonaId(),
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
        Map<Integer, Plan> planes = planService.findAllByFacultadId(facultadId).stream()
                .collect(Collectors.toMap(Plan::getPlanId, Function.identity(), (a, b) -> a));
        Map<String, Carrera> carreras = carreraService.findAllByFacultadId(facultadId).stream()
                .collect(Collectors.toMap(carrera -> carrera.getPlanId() + "." + carrera.getCarreraId(),
                        Function.identity(), (a, b) -> a));

        return personas.stream()
                .map(persona -> toPendiente(persona, pendientes, planes, carreras))
                .toList();
    }

    private PendienteChequera toPendiente(PersonaKey persona, Map<String, InscripcionFacultad> pendientes,
                                          Map<Integer, Plan> planes, Map<String, Carrera> carreras) {
        InscripcionFacultad inscripcion = pendientes.get(persona.getUnified());
        if (inscripcion == null) {
            inscripcion = pendientes.get(persona.getPersonaId() + "." + persona.getDocumentoId());
        }
        Plan plan = inscripcion == null ? null : planes.get(inscripcion.getPlanId());
        Carrera carrera = inscripcion == null ? null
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

    private boolean tieneChequera(InscripcionFacultad inscripto, Integer facultadId, Integer lectivoId,
                                  Integer geograficaId) {
        try {
            if (Objects.equals(facultadId, 15)) {
                chequeraSerieService.findByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                        inscripto.getPersonaId(), inscripto.getDocumentoId(), facultadId, lectivoId, geograficaId);
            } else {
                chequeraSerieService.findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                        inscripto.getPersonaId(), inscripto.getDocumentoId(), facultadId, lectivoId, geograficaId);
            }
            return true;
        } catch (ChequeraSerieException e) {
            return false;
        }
    }

}
