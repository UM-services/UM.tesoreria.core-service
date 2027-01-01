package um.tesoreria.core.hexagonal.consultas.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetAllCarreraUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.GetAllPlanUseCase;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.BajaConsultaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByFacultadUseCase;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.ports.in.GetAllClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetAllTipoChequeraUseCase;
import um.tesoreria.core.hexagonal.consultas.domain.model.BajaReporteConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.ChequeraSerieReporteConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.ClaseChequeraConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.LegajoConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.TipoChequeraConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.ChequerasConsultasGateway;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetAllLectivosUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in.LegajoKeyUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.PersonaKeyQueryUseCase;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ChequerasConsultasGatewayAdapter implements ChequerasConsultasGateway {

    private final GetChequeraSerieByFacultadUseCase getChequeraSerieByFacultadUseCase;
    private final BajaConsultaUseCase bajaConsultaUseCase;
    private final PersonaKeyQueryUseCase personaKeyQueryUseCase;
    private final LegajoKeyUseCase legajoKeyUseCase;
    private final GetAllFacultadesUseCase getAllFacultadesUseCase;
    private final GetAllTipoChequeraUseCase getAllTipoChequeraUseCase;
    private final GetAllClaseChequeraUseCase getAllClaseChequeraUseCase;
    private final GetAllGeograficasUseCase getAllGeograficasUseCase;
    private final GetAllLectivosUseCase getAllLectivosUseCase;
    private final GetAllPlanUseCase getAllPlanUseCase;
    private final GetAllCarreraUseCase getAllCarreraUseCase;

    @Override
    public List<ChequeraSerieReporteConsulta> findSeriesByLectivoAndGeografica(Integer lectivoId, Integer geograficaId) {
        return getChequeraSerieByFacultadUseCase.getAllReporteByLectivoAndGeografica(lectivoId, geograficaId).stream()
                .map(serie -> ChequeraSerieReporteConsulta.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .cursoId(serie.getCursoId())
                        .geograficaId(serie.getGeograficaId())
                        .cuotasPagadas(serie.getCuotasPagadas())
                        .algoPagado(serie.getAlgoPagado())
                        .asentado(serie.getAsentado())
                        .fecha(serie.getFecha())
                        .build())
                .toList();
    }

    @Override
    public List<ChequeraSerieReporteConsulta> findSeriesByLectivo(Integer lectivoId) {
        return getChequeraSerieByFacultadUseCase.getAllReporteByLectivo(lectivoId).stream()
                .map(serie -> ChequeraSerieReporteConsulta.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .cursoId(serie.getCursoId())
                        .geograficaId(serie.getGeograficaId())
                        .cuotasPagadas(serie.getCuotasPagadas())
                        .algoPagado(serie.getAlgoPagado())
                        .asentado(serie.getAsentado())
                        .fecha(serie.getFecha())
                        .build())
                .toList();
    }

    @Override
    public List<BajaReporteConsulta> findBajasByLectivoAndGeografica(Integer lectivoId, Integer geograficaId) {
        return bajaConsultaUseCase.findReporteByLectivoAndGeografica(lectivoId, geograficaId).stream()
                .map(baja -> new BajaReporteConsulta(baja.chequeraId(), baja.fecha(), baja.observaciones(),
                        baja.egresado()))
                .toList();
    }

    @Override
    public Map<String, String> findPersonaApellidoNombreByUnified(List<String> unifieds) {
        return personaKeyQueryUseCase.findAllByUnifiedIn(unifieds, List.of("apellido", "nombre")).stream()
                .collect(Collectors.toMap(persona -> persona.getUnified(), persona -> persona.getApellidoNombre(),
                        (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public Map<String, LegajoConsulta> findLegajosByUnified(List<String> unifieds) {
        return legajoKeyUseCase.findAllByUnifiedIn(unifieds).stream()
                .collect(Collectors.toMap(legajo -> legajo.getUnified(),
                        legajo -> new LegajoConsulta(legajo.getUnified(), legajo.getFacultadId(),
                                legajo.getPlanId(), legajo.getCarreraId()),
                        (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public Map<Integer, String> findFacultadNombres() {
        return getAllFacultadesUseCase.getAll().stream()
                .collect(Collectors.toMap(facultad -> facultad.getFacultadId(), facultad -> facultad.getNombre(),
                        (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public Map<Integer, TipoChequeraConsulta> findTiposChequera() {
        return getAllTipoChequeraUseCase.getAllTipoChequera().stream()
                .collect(Collectors.toMap(tipo -> tipo.getTipoChequeraId(),
                        tipo -> new TipoChequeraConsulta(tipo.getTipoChequeraId(), tipo.getNombre(),
                                tipo.getClaseChequeraId()),
                        (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public Map<Integer, ClaseChequeraConsulta> findClasesChequera() {
        return getAllClaseChequeraUseCase.getAllClaseChequera().stream()
                .collect(Collectors.toMap(clase -> clase.getClaseChequeraId(),
                        clase -> new ClaseChequeraConsulta(clase.getClaseChequeraId(), clase.getNombre(),
                                clase.getGrado()),
                        (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public Map<Integer, String> findGeograficaNombres() {
        return getAllGeograficasUseCase.getAllGeograficas().stream()
                .collect(Collectors.toMap(geografica -> geografica.getGeograficaId(),
                        geografica -> geografica.getNombre(), (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public Map<Integer, String> findLectivoNombres() {
        return getAllLectivosUseCase.getAllLectivos().stream()
                .collect(Collectors.toMap(lectivo -> lectivo.getLectivoId(), lectivo -> lectivo.getNombre(),
                        (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public Map<String, String> findPlanNombres() {
        return getAllPlanUseCase.getAllPlan().stream()
                .collect(Collectors.toMap(plan -> plan.getFacultadId() + "." + plan.getPlanId(),
                        plan -> plan.getNombre(), (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public Map<String, String> findCarreraNombres() {
        return getAllCarreraUseCase.getAllCarrera().stream()
                .collect(Collectors.toMap(carrera -> carrera.getFacultadId() + "." + carrera.getPlanId() + "."
                        + carrera.getCarreraId(), carrera -> carrera.getNombre(), (a, b) -> a, LinkedHashMap::new));
    }
}
