package um.tesoreria.core.hexagonal.consultas.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.consultas.application.service.ConsultaReporteUtil;
import um.tesoreria.core.hexagonal.consultas.domain.model.ConsultaReporte;
import um.tesoreria.core.hexagonal.consultas.domain.ports.in.MorosidadUseCase;
import um.tesoreria.core.kotlin.model.view.ChequeraCuotaDeuda;
import um.tesoreria.core.repository.view.ChequeraCuotaDeudaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MorosidadUseCaseImpl implements MorosidadUseCase {

    private final ChequeraCuotaDeudaRepository repository;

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

    private ConsultaReporte construir(List<ChequeraCuotaDeuda> cuotas, String titulo) {
        List<String> columnas = List.of("Facultad", "Lectivo", "Sede", "Tipo", "Documento", "Apellido, Nombre",
                "Chequera", "Cuota", "Vencimiento", "Días mora", "Importe");
        List<List<Object>> filas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (ChequeraCuotaDeuda cuota : cuotas) {
            var serie = cuota.getChequeraSerie();
            var persona = serie == null ? null : serie.getPersona();
            var facultad = serie == null ? null : serie.getFacultad();
            var tipo = serie == null ? null : serie.getTipoChequera();
            var lectivo = serie == null ? null : serie.getLectivo();
            var sede = serie == null ? null : serie.getGeografica();
            var vencimiento = cuota.getVencimiento1();
            long diasMora = vencimiento == null ? 0 : Math.max(0, ChronoUnit.DAYS.between(vencimiento, OffsetDateTime.now()));

            List<Object> fila = new ArrayList<>();
            fila.add(facultad == null ? "" : facultad.getNombre());
            fila.add(lectivo == null ? "" : lectivo.getNombre());
            fila.add(sede == null ? "" : sede.getNombre());
            fila.add(tipo == null ? "" : tipo.getNombre());
            fila.add(serie == null ? "" : serie.getPersonaId() + "." + serie.getDocumentoId());
            fila.add(persona == null ? "" : persona.getApellido() + ", " + persona.getNombre());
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

}
