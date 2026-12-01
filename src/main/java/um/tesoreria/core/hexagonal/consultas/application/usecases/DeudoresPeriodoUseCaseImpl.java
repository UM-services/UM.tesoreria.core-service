package um.tesoreria.core.hexagonal.consultas.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.consultas.application.service.ConsultaReporteUtil;
import um.tesoreria.core.hexagonal.consultas.domain.model.ConsultaReporte;
import um.tesoreria.core.hexagonal.consultas.domain.ports.in.DeudoresPeriodoUseCase;
import um.tesoreria.core.kotlin.model.view.ChequeraCuotaDeuda;
import um.tesoreria.core.repository.view.ChequeraCuotaDeudaRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DeudoresPeriodoUseCaseImpl implements DeudoresPeriodoUseCase {

    private final ChequeraCuotaDeudaRepository repository;

    @Override
    public ConsultaReporte generar(Integer anho, Integer mes, Integer geograficaId, boolean detalle) {
        var cuotas = repository.findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                geograficaId, mes, anho, (byte) 0, (byte) 0, BigDecimal.ZERO);
        String titulo = "Deudores por período - " + mes + "/" + anho + (detalle ? " (detalle)" : " (resumen)");
        return detalle ? construirDetalle(cuotas, titulo) : construirResumen(cuotas, titulo);
    }

    private ConsultaReporte construirDetalle(List<ChequeraCuotaDeuda> cuotas, String titulo) {
        List<String> columnas = List.of("Facultad", "Lectivo", "Sede", "Tipo", "Documento", "Apellido, Nombre",
                "Chequera", "Cuota", "Vencimiento", "Importe");
        List<List<Object>> filas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (ChequeraCuotaDeuda cuota : cuotas) {
            var serie = cuota.getChequeraSerie();
            var persona = serie == null ? null : serie.getPersona();
            var facultad = serie == null ? null : serie.getFacultad();
            var tipo = serie == null ? null : serie.getTipoChequera();
            var lectivo = serie == null ? null : serie.getLectivo();
            var sede = serie == null ? null : serie.getGeografica();

            List<Object> fila = new ArrayList<>();
            fila.add(facultad == null ? "" : facultad.getNombre());
            fila.add(lectivo == null ? "" : lectivo.getNombre());
            fila.add(sede == null ? "" : sede.getNombre());
            fila.add(tipo == null ? "" : tipo.getNombre());
            fila.add(serie == null ? "" : serie.getPersonaId() + "." + serie.getDocumentoId());
            fila.add(persona == null ? "" : persona.getApellido() + ", " + persona.getNombre());
            fila.add(cuota.getFacultadId() + "/" + cuota.getTipoChequeraId() + "/" + cuota.getChequeraSerieId());
            fila.add(cuota.getMes() + "/" + cuota.getAnho());
            fila.add(ConsultaReporteUtil.fecha(cuota.getVencimiento1()));
            fila.add(cuota.getImporte1());
            filas.add(fila);
            total = total.add(cuota.getImporte1() == null ? BigDecimal.ZERO : cuota.getImporte1());
        }

        agregarTotal(filas, columnas.size(), total);
        return ConsultaReporte.builder().titulo(titulo).columnas(columnas).filas(filas).build();
    }

    private ConsultaReporte construirResumen(List<ChequeraCuotaDeuda> cuotas, String titulo) {
        List<String> columnas = List.of("Facultad", "Lectivo", "Sede", "Tipo", "Documento", "Apellido, Nombre",
                "Chequera", "Cuotas impagas", "Importe total");
        Map<String, List<ChequeraCuotaDeuda>> agrupadas = new LinkedHashMap<>();
        for (ChequeraCuotaDeuda cuota : cuotas) {
            String clave = cuota.getFacultadId() + "." + cuota.getTipoChequeraId() + "." + cuota.getChequeraSerieId();
            agrupadas.computeIfAbsent(clave, key -> new ArrayList<>()).add(cuota);
        }

        List<List<Object>> filas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (List<ChequeraCuotaDeuda> grupo : agrupadas.values()) {
            ChequeraCuotaDeuda cuota = grupo.get(0);
            var serie = cuota.getChequeraSerie();
            var persona = serie == null ? null : serie.getPersona();
            var facultad = serie == null ? null : serie.getFacultad();
            var tipo = serie == null ? null : serie.getTipoChequera();
            var lectivo = serie == null ? null : serie.getLectivo();
            var sede = serie == null ? null : serie.getGeografica();
            BigDecimal importe = grupo.stream()
                    .map(ChequeraCuotaDeuda::getImporte1)
                    .filter(java.util.Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            List<Object> fila = new ArrayList<>();
            fila.add(facultad == null ? "" : facultad.getNombre());
            fila.add(lectivo == null ? "" : lectivo.getNombre());
            fila.add(sede == null ? "" : sede.getNombre());
            fila.add(tipo == null ? "" : tipo.getNombre());
            fila.add(serie == null ? "" : serie.getPersonaId() + "." + serie.getDocumentoId());
            fila.add(persona == null ? "" : persona.getApellido() + ", " + persona.getNombre());
            fila.add(cuota.getFacultadId() + "/" + cuota.getTipoChequeraId() + "/" + cuota.getChequeraSerieId());
            fila.add(grupo.size());
            fila.add(importe);
            filas.add(fila);
            total = total.add(importe);
        }

        agregarTotal(filas, columnas.size(), total);
        return ConsultaReporte.builder().titulo(titulo).columnas(columnas).filas(filas).build();
    }

    private void agregarTotal(List<List<Object>> filas, int columnas, BigDecimal total) {
        if (filas.isEmpty()) {
            return;
        }
        List<Object> totalFila = new ArrayList<>(Collections.nCopies(columnas, ""));
        totalFila.set(0, "TOTAL");
        totalFila.set(columnas - 1, total);
        filas.add(totalFila);
    }

}
