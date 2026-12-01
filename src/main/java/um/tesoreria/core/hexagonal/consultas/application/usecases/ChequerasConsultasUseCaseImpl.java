package um.tesoreria.core.hexagonal.consultas.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.application.service.BajaService;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.repository.BajaReporteProjection;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieReporte;
import um.tesoreria.core.hexagonal.chequera.claseChequera.application.service.ClaseChequeraService;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.model.ClaseChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.application.service.TipoChequeraService;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.consultas.application.service.ConsultaReporteUtil;
import um.tesoreria.core.hexagonal.consultas.domain.model.ConsultaReporte;
import um.tesoreria.core.hexagonal.consultas.domain.ports.in.ChequerasConsultasUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.application.service.FacultadService;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.geografica.application.service.GeograficaService;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;
import um.tesoreria.core.hexagonal.lectivo.application.service.LectivoService;
import um.tesoreria.core.hexagonal.lectivo.domain.model.Lectivo;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.kotlin.model.Carrera;
import um.tesoreria.core.kotlin.model.Plan;
import um.tesoreria.core.model.view.LegajoKey;
import um.tesoreria.core.service.CarreraService;
import um.tesoreria.core.service.PlanService;
import um.tesoreria.core.service.view.LegajoKeyService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ChequerasConsultasUseCaseImpl implements ChequerasConsultasUseCase {

    private final ChequeraSerieService chequeraSerieService;
    private final LegajoKeyService legajoKeyService;
    private final PersonaKeyService personaKeyService;
    private final PlanService planService;
    private final CarreraService carreraService;
    private final FacultadService facultadService;
    private final TipoChequeraService tipoChequeraService;
    private final ClaseChequeraService claseChequeraService;
    private final GeograficaService geograficaService;
    private final LectivoService lectivoService;
    private final BajaService bajaService;

    @Override
    public ConsultaReporte carrera(Integer lectivoId, Integer geograficaId) {
        var series = chequeraSerieService.findReporteByLectivoIdAndGeograficaId(lectivoId, geograficaId);
        return construir(series, "Chequeras de Grado por Carrera", false, false, List.of());
    }

    @Override
    public ConsultaReporte bajasCarrera(Integer lectivoId, Integer geograficaId) {
        var series = chequeraSerieService.findReporteByLectivoIdAndGeograficaId(lectivoId, geograficaId);
        var bajas = bajaService.findReporteByLectivoAndGeografica(lectivoId, geograficaId);
        return construir(series, "Bajas de Chequeras de Grado por Carrera", true, false, bajas);
    }

    @Override
    public ConsultaReporte curso(Integer lectivoId) {
        var series = chequeraSerieService.findReporteByLectivoId(lectivoId);
        return construir(series, "Chequeras de Grado por Curso", false, true, List.of());
    }

    private ConsultaReporte construir(List<ChequeraSerieReporte> series, String titulo, boolean bajas,
                                      boolean porCurso, List<BajaReporteProjection> bajasList) {
        if (series.isEmpty()) {
            return ConsultaReporte.builder()
                    .titulo(titulo)
                    .columnas(columnas(bajas))
                    .filas(List.of())
                    .build();
        }

        var unifieds = series.stream().map(ChequeraSerieReporte::getPersonaKey).collect(Collectors.toCollection(LinkedHashSet::new));
        Map<String, PersonaKey> personas = personaKeyService
                .findAllByUnifiedIn(new ArrayList<>(unifieds), List.of("apellido", "nombre")).stream()
                .collect(Collectors.toMap(PersonaKey::getUnified, Function.identity(), (a, b) -> a));
        Map<String, LegajoKey> legajos = legajoKeyService.findAllByUnifiedIn(new ArrayList<>(unifieds)).stream()
                .collect(Collectors.toMap(LegajoKey::getUnified, Function.identity(), (a, b) -> a));
        Map<Integer, Facultad> facultades = facultadService.findAll().stream()
                .collect(Collectors.toMap(Facultad::getFacultadId, Function.identity(), (a, b) -> a));
        Map<Integer, TipoChequera> tipos = tipoChequeraService.findAll().stream()
                .collect(Collectors.toMap(TipoChequera::getTipoChequeraId, Function.identity(), (a, b) -> a));
        Map<Integer, ClaseChequera> clases = claseChequeraService.findAll().stream()
                .collect(Collectors.toMap(ClaseChequera::getClaseChequeraId, Function.identity(), (a, b) -> a));
        Map<Integer, Geografica> sedes = geograficaService.findAll().stream()
                .collect(Collectors.toMap(Geografica::getGeograficaId, Function.identity(), (a, b) -> a));
        Map<Integer, Lectivo> lectivos = lectivoService.findAll().stream()
                .collect(Collectors.toMap(Lectivo::getLectivoId, Function.identity(), (a, b) -> a));
        Map<String, Plan> planes = planService.findAll().stream()
                .collect(Collectors.toMap(plan -> plan.getFacultadId() + "." + plan.getPlanId(), Function.identity(),
                        (a, b) -> a));
        Map<String, Carrera> carreras = carreraService.findAll().stream()
                .collect(Collectors.toMap(carrera -> carrera.getFacultadId() + "." + carrera.getPlanId() + "."
                        + carrera.getCarreraId(), Function.identity(), (a, b) -> a));
        Map<Long, BajaReporteProjection> bajasPorChequera = bajas
                ? bajasList.stream()
                        .filter(baja -> baja.getChequeraId() != null)
                        .collect(Collectors.toMap(BajaReporteProjection::getChequeraId, Function.identity(),
                                (a, b) -> a))
                : Map.of();

        List<List<Object>> filas = new ArrayList<>();
        for (ChequeraSerieReporte serie : series) {
            TipoChequera tipo = tipos.get(serie.getTipoChequeraId());
            ClaseChequera clase = tipo == null ? null : clases.get(tipo.getClaseChequeraId());
            if (clase != null && !esGrado(clase)) {
                continue;
            }
            BajaReporteProjection baja = bajas ? bajasPorChequera.get(serie.getChequeraId()) : null;
            if (bajas && baja == null) {
                continue;
            }

            LegajoKey legajo = legajos.get(serie.getPersonaKey());
            PersonaKey persona = personas.get(serie.getPersonaKey());
            Facultad facultad = facultades.get(serie.getFacultadId());
            Geografica sede = sedes.get(serie.getGeograficaId());
            Lectivo lectivo = lectivos.get(serie.getLectivoId());
            Plan plan = legajo == null ? null : planes.get(legajo.getFacultadId() + "." + legajo.getPlanId());
            Carrera carrera = legajo == null ? null
                    : carreras.get(legajo.getFacultadId() + "." + legajo.getPlanId() + "." + legajo.getCarreraId());

            List<Object> fila = new ArrayList<>();
            fila.add(facultad == null ? "" : facultad.getNombre());
            fila.add(sede == null ? "" : sede.getNombre());
            fila.add(lectivo == null ? "" : lectivo.getNombre());
            fila.add(tipo == null ? "" : tipo.getNombre());
            fila.add(serie.getFacultadId() + "/" + serie.getTipoChequeraId() + "/" + serie.getChequeraSerieId());
            fila.add(serie.getPersonaId() + "." + serie.getDocumentoId());
            fila.add(persona == null ? "" : persona.getApellidoNombre());
            fila.add(plan == null ? "" : plan.getNombre());
            fila.add(carrera == null ? "" : carrera.getNombre());
            fila.add(ConsultaReporteUtil.entero(serie.getCursoId()));
            fila.add(serie.getCuotasPagadas() == null ? 0 : serie.getCuotasPagadas());
            fila.add(ConsultaReporteUtil.siNo(serie.getAlgoPagado()));
            fila.add(ConsultaReporteUtil.siNo(serie.getAsentado()));
            fila.add(ConsultaReporteUtil.fecha(serie.getFecha()));
            if (bajas) {
                fila.add(ConsultaReporteUtil.fecha(baja.getFecha()));
                fila.add(ConsultaReporteUtil.texto(baja.getObservaciones()));
                fila.add(ConsultaReporteUtil.siNo(baja.getEgresado()));
            }
            filas.add(fila);
        }

        filas.sort(Comparator
                .comparing((List<Object> fila) -> porCurso ? fila.get(9).toString() : fila.get(0).toString())
                .thenComparing(fila -> fila.get(8).toString())
                .thenComparing(fila -> fila.get(6).toString()));

        return ConsultaReporte.builder()
                .titulo(titulo)
                .columnas(columnas(bajas))
                .filas(filas)
                .build();
    }

    private boolean esGrado(ClaseChequera clase) {
        return clase.getGrado() != null && clase.getGrado() == 1;
    }

    private List<String> columnas(boolean bajas) {
        List<String> columnas = new ArrayList<>(List.of("Facultad", "Sede", "Lectivo", "Tipo", "Chequera",
                "Documento", "Apellido, Nombre", "Plan", "Carrera", "Curso", "Cuotas pagadas", "Algo pagado",
                "Asentado", "Fecha"));
        if (bajas) {
            columnas.addAll(List.of("Fecha baja", "Observaciones", "Egresado"));
        }
        return columnas;
    }

}
