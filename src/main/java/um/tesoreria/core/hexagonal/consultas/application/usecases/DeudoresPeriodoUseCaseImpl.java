package um.tesoreria.core.hexagonal.consultas.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.consultas.application.service.ConsultaReporteUtil;
import um.tesoreria.core.hexagonal.consultas.domain.model.ConsultaReporte;
import um.tesoreria.core.hexagonal.consultas.domain.model.CuotaDeudaConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.ports.in.DeudoresPeriodoUseCase;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.CuotaDeudaConsultaRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DeudoresPeriodoUseCaseImpl implements DeudoresPeriodoUseCase {

    private final CuotaDeudaConsultaRepository repository;

    @Override
    public ConsultaReporte generar(Integer anho, Integer mes, Integer geograficaId, boolean detalle) {
        var cuotas = repository.findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                geograficaId, mes, anho, (byte) 0, (byte) 0, BigDecimal.ZERO);
        String titulo = "Deudores por período - " + mes + "/" + anho + (detalle ? " (detalle)" : " (resumen)");
        return detalle ? construirDetalle(cuotas, titulo) : construirResumen(cuotas, titulo);
    }

    private ConsultaReporte construirDetalle(List<CuotaDeudaConsulta> cuotas, String titulo) {
        List<String> columnas = List.of("Facultad", "Lectivo", "Sede", "Tipo", "Documento", "Apellido, Nombre",
                "Chequera", "Cuota", "Vencimiento", "Importe");
        List<List<Object>> filas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CuotaDeudaConsulta cuota : cuotas) {
            List<Object> fila = new ArrayList<>();
            fila.add(texto(cuota.getFacultadNombre()));
            fila.add(texto(cuota.getLectivoNombre()));
            fila.add(texto(cuota.getGeograficaNombre()));
            fila.add(texto(cuota.getTipoChequeraNombre()));
            fila.add(documento(cuota));
            fila.add(persona(cuota));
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

    private ConsultaReporte construirResumen(List<CuotaDeudaConsulta> cuotas, String titulo) {
        List<String> columnas = List.of("Facultad", "Lectivo", "Sede", "Tipo", "Documento", "Apellido, Nombre",
                "Chequera", "Cuotas impagas", "Importe total");
        Map<String, List<CuotaDeudaConsulta>> agrupadas = new LinkedHashMap<>();
        for (CuotaDeudaConsulta cuota : cuotas) {
            String clave = cuota.getFacultadId() + "." + cuota.getTipoChequeraId() + "." + cuota.getChequeraSerieId();
            agrupadas.computeIfAbsent(clave, key -> new ArrayList<>()).add(cuota);
        }

        List<List<Object>> filas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (List<CuotaDeudaConsulta> grupo : agrupadas.values()) {
            CuotaDeudaConsulta cuota = grupo.get(0);
            BigDecimal importe = grupo.stream()
                    .map(CuotaDeudaConsulta::getImporte1)
                    .filter(java.util.Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            List<Object> fila = new ArrayList<>();
            fila.add(texto(cuota.getFacultadNombre()));
            fila.add(texto(cuota.getLectivoNombre()));
            fila.add(texto(cuota.getGeograficaNombre()));
            fila.add(texto(cuota.getTipoChequeraNombre()));
            fila.add(documento(cuota));
            fila.add(persona(cuota));
            fila.add(cuota.getFacultadId() + "/" + cuota.getTipoChequeraId() + "/" + cuota.getChequeraSerieId());
            fila.add(grupo.size());
            fila.add(importe);
            filas.add(fila);
            total = total.add(importe);
        }

        agregarTotal(filas, columnas.size(), total);
        return ConsultaReporte.builder().titulo(titulo).columnas(columnas).filas(filas).build();
    }

    private String texto(String value) {
        return value == null ? "" : value;
    }

    private String documento(CuotaDeudaConsulta cuota) {
        return cuota.getPersonaId() == null ? "" : cuota.getPersonaId() + "." + cuota.getDocumentoId();
    }

    private String persona(CuotaDeudaConsulta cuota) {
        if (cuota.getApellido() == null && cuota.getNombre() == null) {
            return "";
        }
        return cuota.getApellido() + ", " + cuota.getNombre();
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
