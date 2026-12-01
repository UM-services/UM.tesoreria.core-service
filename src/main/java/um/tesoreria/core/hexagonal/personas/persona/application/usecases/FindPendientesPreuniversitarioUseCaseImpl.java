package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.extern.consumer.LegajoFacultadConsumer;
import um.tesoreria.core.extern.consumer.PreInscripcionFacultadConsumer;
import um.tesoreria.core.extern.model.kotlin.LegajoFacultad;
import um.tesoreria.core.extern.model.kotlin.PreInscripcionFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PendienteChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindPendientesPreuniversitarioUseCase;
import um.tesoreria.core.kotlin.model.Carrera;
import um.tesoreria.core.kotlin.model.Plan;
import um.tesoreria.core.service.CarreraService;
import um.tesoreria.core.service.PlanService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class FindPendientesPreuniversitarioUseCaseImpl implements FindPendientesPreuniversitarioUseCase {

    private final PreInscripcionFacultadConsumer preInscripcionFacultadConsumer;
    private final LegajoFacultadConsumer legajoFacultadConsumer;
    private final ChequeraSerieService chequeraSerieService;
    private final PersonaKeyService personaKeyService;
    private final PlanService planService;
    private final CarreraService carreraService;

    @Override
    public List<PendienteChequera> findPendientes(Integer facultadId, Integer lectivoId, Integer geograficaId) {
        List<PreInscripcionFacultad> preinscriptos = preInscripcionFacultadConsumer
                .findAllByPreInscriptos(facultadId, lectivoId, geograficaId);

        Map<String, PreInscripcionFacultad> pendientes = new LinkedHashMap<>();
        Map<String, LegajoFacultad> legajos = new LinkedHashMap<>();
        for (PreInscripcionFacultad preinscripto : preinscriptos) {
            if (tieneChequera(preinscripto, facultadId, lectivoId, geograficaId)) {
                continue;
            }
            try {
                LegajoFacultad legajo = legajoFacultadConsumer.findByPersona(facultadId,
                        preinscripto.getPersonaId(), preinscripto.getDocumentoId());
                if (legajo != null) {
                    legajos.put(preinscripto.getPersonaKey(), legajo);
                }
            } catch (Exception e) {
                log.debug("Sin legajo para {}/{}: {}", preinscripto.getPersonaId(), preinscripto.getDocumentoId(),
                        e.getMessage());
            }
            pendientes.put(preinscripto.getPersonaKey(), preinscripto);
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
                .map(persona -> toPendiente(persona, pendientes, legajos, planes, carreras))
                .toList();
    }

    private PendienteChequera toPendiente(PersonaKey persona, Map<String, PreInscripcionFacultad> pendientes,
                                          Map<String, LegajoFacultad> legajos, Map<Integer, Plan> planes,
                                          Map<String, Carrera> carreras) {
        String key = persona.getUnified();
        PreInscripcionFacultad preinscripcion = pendientes.get(key);
        LegajoFacultad legajo = legajos.get(key);
        if (preinscripcion == null) {
            key = persona.getPersonaId() + "." + persona.getDocumentoId();
            preinscripcion = pendientes.get(key);
            legajo = legajos.get(key);
        }
        Integer planId = legajo == null ? null : legajo.getPlanId();
        Integer carreraId = legajo == null ? null : legajo.getCarreraId();
        Plan plan = planId == null ? null : planes.get(planId);
        Carrera carrera = planId == null || carreraId == null ? null
                : carreras.get(planId + "." + carreraId);

        return PendienteChequera.builder()
                .personaId(persona.getPersonaId())
                .documentoId(persona.getDocumentoId())
                .apellido(persona.getApellido())
                .nombre(persona.getNombre())
                .apellidoNombre(persona.getApellidoNombre())
                .planId(planId)
                .planNombre(plan == null ? "" : plan.getNombre())
                .carreraId(carreraId)
                .carreraNombre(carrera == null ? "" : carrera.getNombre())
                .curso(null)
                .observaciones(preinscripcion == null || preinscripcion.getObservaciones() == null ? ""
                        : preinscripcion.getObservaciones())
                .build();
    }

    private boolean tieneChequera(PreInscripcionFacultad preinscripto, Integer facultadId, Integer lectivoId,
                                  Integer geograficaId) {
        try {
            chequeraSerieService.findPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                    preinscripto.getPersonaId(), preinscripto.getDocumentoId(), facultadId, lectivoId - 1,
                    geograficaId);
            return true;
        } catch (ChequeraSerieException e) {
            return false;
        }
    }

}
