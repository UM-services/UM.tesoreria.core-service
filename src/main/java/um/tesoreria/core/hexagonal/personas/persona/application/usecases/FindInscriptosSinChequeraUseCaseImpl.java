package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieException;
import um.tesoreria.core.extern.consumer.InscripcionFacultadConsumer;
import um.tesoreria.core.extern.consumer.LegajoFacultadConsumer;
import um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model.InscripcionFacultad;
import um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model.LegajoFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindInscriptosSinChequeraUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;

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

    private final InscripcionFacultadConsumer inscripcionFacultadConsumer;
    private final ChequeraSerieService chequeraSerieService;
    private final LegajoFacultadConsumer legajoFacultadConsumer;
    private final PersonaKeyService personaKeyService;

    @Override
    public List<PersonaKey> findAllInscriptosSinChequera(Integer facultadId, Integer lectivoId, Integer geograficaId, Integer curso) {
        Map<String, InscripcionFacultad> inscriptos = inscripcionFacultadConsumer
                .findAllByCursoSinProvisoria(facultadId, lectivoId, geograficaId, curso)
                .stream().collect(Collectors.toMap(InscripcionFacultad::getPersonaKey, Function.identity(),
                        (inscripto, replacement) -> inscripto));
        // Elimina los que ya tengan chequera
        Map<String, InscripcionFacultad> pendientes = new HashMap<>();
        for (InscripcionFacultad inscripto : inscriptos.values()) {
            boolean add = true;
            try {
                ChequeraSerie chequeraSerie;
                if (facultadId == 15) {
                    chequeraSerie = chequeraSerieService
                            .findByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                                    inscripto.getPersonaId(), inscripto.getDocumentoId(), facultadId, lectivoId,
                                    geograficaId);
                } else {
                    chequeraSerie = chequeraSerieService
                            .findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                                    inscripto.getPersonaId(), inscripto.getDocumentoId(), facultadId, lectivoId,
                                    geograficaId);
                }
                add = false;
            } catch (ChequeraSerieException e) {
                log.debug("Sin chequera");
            }
            // Verifica los alumnos de intercambio
            if (add) {
                try {
                    LegajoFacultad legajo = legajoFacultadConsumer.findByPersona(facultadId, inscripto.getPersonaId(), inscripto.getDocumentoId());
                    if (legajo.getIntercambio() == 1) {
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
