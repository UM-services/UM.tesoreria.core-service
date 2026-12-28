package um.tesoreria.core.hexagonal.consultas.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.consultas.application.service.ConsultaReporteUtil;
import um.tesoreria.core.hexagonal.consultas.domain.model.ConsultaReporte;
import um.tesoreria.core.hexagonal.consultas.domain.model.CuotaDeudaConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.ports.in.MorosidadUseCase;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.CuotaDeudaConsultaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MorosidadUseCaseImpl implements MorosidadUseCase {

    private final CuotaDeudaConsultaRepository repository;

    @Override
    public ConsultaReporte mensual(Integer facultadId, Integer lectivoId, Integer anho, Integer mes, Integer plazo) {
        OffsetDateTime fechaLimite = OffsetDateTime.now().minusDays(plazo == null ? 0 : plazo);
        var cuotas = repository
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, lectivoId, mes, anho, (byte) 0, (byte) 0, fechaLimite, BigDecimal.ZERO);
        return construir(cuotas, "Morosidad mensual - " + mes + "/" + anho + " - plazo " + plazo + " días");
    }

    @Override
    public ConsultaReporte global(Integer facultadId, Integer lectivoId, Integer plazo) {
        OffsetDateTime fechaLimite = OffsetDateTime.now().minusDays(plazo == null ? 0 : plazo);
        var cuotas = repository
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, lectivoId, (byte) 0, (byte) 0, fechaLimite, BigDecimal.ZERO);
        return construir(cuotas, "Morosidad global - plazo " + plazo + " días");
    }

    private ConsultaReporte construir(List<CuotaDeudaConsulta> cuotas, String titulo) {
        List<String> columnas = List.of("Facultad", "Lectivo", "Sede", "Tipo", "Documento", "Apellido, Nombre",
                "Chequera", "Cuota", "Vencimiento", "Días mora", "Importe");
        List<List<Object>> filas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CuotaDeudaConsulta cuota : cuotas) {
            OffsetDateTime vencimiento = cuota.getVencimiento1();
            long diasMora = vencimiento == null ? 0 : Math.max(0, ChronoUnit.DAYS.between(vencimiento, OffsetDateTime.now()));

            List<Object> fila = new ArrayList<>();
            fila.add(texto(cuota.getFacultadNombre()));
            fila.add(texto(cuota.getLectivoNombre()));
            fila.add(texto(cuota.getGeograficaNombre()));
            fila.add(texto(cuota.getTipoChequeraNombre()));
            fila.add(documento(cuota));
            fila.add(persona(cuota));
            fila.add(cuota.getFacultadId() + "/" + cuota.getTipoChequeraId() + "/" + cuota.getChequeraSerieId());
            fila.add(cuota.getMes() + "/" + cuota.getAnho());
            fila.add(ConsultaReporteUtil.fecha(vencimiento));
            fila.add(diasMora);
            fila.add(cuota.getImporte1());
            filas.add(fila);
            total = total.add(cuota.getImporte1() == null ? BigDecimal.ZERO : cuota.getImporte1());
        }

        if (!filas.isEmpty()) {
            List<Object> totalFila = new ArrayList<>(Collections.nCopies(columnas.size(), ""));
            totalFila.set(0, "TOTAL");
            totalFila.set(columnas.size() - 1, total);
            filas.add(totalFila);
        }

        return ConsultaReporte.builder()
                .titulo(titulo)
                .columnas(columnas)
                .filas(filas)
                .build();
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

}
