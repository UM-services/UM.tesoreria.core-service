package um.tesoreria.core.hexagonal.consultas.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.consultas.application.service.ConsultaReporteUtil;
import um.tesoreria.core.hexagonal.consultas.domain.model.BajaReporteConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.ChequeraSerieReporteConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.ClaseChequeraConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.ConsultaReporte;
import um.tesoreria.core.hexagonal.consultas.domain.model.LegajoConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.TipoChequeraConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.ports.in.ChequerasConsultasUseCase;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.ChequerasConsultasGateway;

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

    private final ChequerasConsultasGateway gateway;

    @Override
    public ConsultaReporte carrera(Integer lectivoId, Integer geograficaId) {
        var series = gateway.findSeriesByLectivoAndGeografica(lectivoId, geograficaId);
        return construir(series, "Chequeras de Grado por Carrera", false, false, List.of());
    }

    @Override
    public ConsultaReporte bajasCarrera(Integer lectivoId, Integer geograficaId) {
        var series = gateway.findSeriesByLectivoAndGeografica(lectivoId, geograficaId);
        var bajas = gateway.findBajasByLectivoAndGeografica(lectivoId, geograficaId);
        return construir(series, "Bajas de Chequeras de Grado por Carrera", true, false, bajas);
    }

    @Override
    public ConsultaReporte curso(Integer lectivoId) {
        var series = gateway.findSeriesByLectivo(lectivoId);
        return construir(series, "Chequeras de Grado por Curso", false, true, List.of());
    }

    private ConsultaReporte construir(List<ChequeraSerieReporteConsulta> series, String titulo, boolean bajas,
                                      boolean porCurso, List<BajaReporteConsulta> bajasList) {
        if (series.isEmpty()) {
            return ConsultaReporte.builder()
                    .titulo(titulo)
                    .columnas(columnas(bajas))
                    .filas(List.of())
                    .build();
        }

        var unifieds = series.stream().map(ChequeraSerieReporteConsulta::getPersonaKey)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<String, String> personas = gateway.findPersonaApellidoNombreByUnified(new ArrayList<>(unifieds));
        Map<String, LegajoConsulta> legajos = gateway.findLegajosByUnified(new ArrayList<>(unifieds));
        Map<Integer, String> facultades = gateway.findFacultadNombres();
        Map<Integer, TipoChequeraConsulta> tipos = gateway.findTiposChequera();
        Map<Integer, ClaseChequeraConsulta> clases = gateway.findClasesChequera();
        Map<Integer, String> sedes = gateway.findGeograficaNombres();
        Map<Integer, String> lectivos = gateway.findLectivoNombres();
        Map<String, String> planes = gateway.findPlanNombres();
        Map<String, String> carreras = gateway.findCarreraNombres();
        Map<Long, BajaReporteConsulta> bajasPorChequera = bajas
                ? bajasList.stream()
                        .filter(baja -> baja.chequeraId() != null)
                        .collect(Collectors.toMap(BajaReporteConsulta::chequeraId, Function.identity(),
                                (a, b) -> a))
                : Map.of();

        List<List<Object>> filas = new ArrayList<>();
        for (ChequeraSerieReporteConsulta serie : series) {
            TipoChequeraConsulta tipo = tipos.get(serie.getTipoChequeraId());
            ClaseChequeraConsulta clase = tipo == null ? null : clases.get(tipo.claseChequeraId());
            if (clase != null && !esGrado(clase)) {
                continue;
            }
            BajaReporteConsulta baja = bajas ? bajasPorChequera.get(serie.getChequeraId()) : null;
            if (bajas && baja == null) {
                continue;
            }

            LegajoConsulta legajo = legajos.get(serie.getPersonaKey());
            String persona = personas.get(serie.getPersonaKey());
            String facultad = facultades.get(serie.getFacultadId());
            String sede = sedes.get(serie.getGeograficaId());
            String lectivo = lectivos.get(serie.getLectivoId());
            String plan = legajo == null ? null : planes.get(legajo.facultadId() + "." + legajo.planId());
            String carrera = legajo == null ? null
                    : carreras.get(legajo.facultadId() + "." + legajo.planId() + "." + legajo.carreraId());

            List<Object> fila = new ArrayList<>();
            fila.add(facultad == null ? "" : facultad);
            fila.add(sede == null ? "" : sede);
            fila.add(lectivo == null ? "" : lectivo);
            fila.add(tipo == null ? "" : tipo.nombre());
            fila.add(serie.getFacultadId() + "/" + serie.getTipoChequeraId() + "/" + serie.getChequeraSerieId());
            fila.add(serie.getPersonaId() + "." + serie.getDocumentoId());
            fila.add(persona == null ? "" : persona);
            fila.add(plan == null ? "" : plan);
            fila.add(carrera == null ? "" : carrera);
            fila.add(ConsultaReporteUtil.entero(serie.getCursoId()));
            fila.add(serie.getCuotasPagadas() == null ? 0 : serie.getCuotasPagadas());
            fila.add(ConsultaReporteUtil.siNo(serie.getAlgoPagado()));
            fila.add(ConsultaReporteUtil.siNo(serie.getAsentado()));
            fila.add(ConsultaReporteUtil.fecha(serie.getFecha()));
            if (bajas) {
                fila.add(ConsultaReporteUtil.fecha(baja.fecha()));
                fila.add(ConsultaReporteUtil.texto(baja.observaciones()));
                fila.add(ConsultaReporteUtil.siNo(baja.egresado()));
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

    private boolean esGrado(ClaseChequeraConsulta clase) {
        return clase.grado() != null && clase.grado() == 1;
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
