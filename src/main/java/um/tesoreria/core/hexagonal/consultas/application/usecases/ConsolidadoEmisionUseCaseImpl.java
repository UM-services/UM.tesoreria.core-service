package um.tesoreria.core.hexagonal.consultas.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.consultas.domain.model.ConsolidadoEmisionChequera;
import um.tesoreria.core.hexagonal.consultas.domain.model.CuotaActiva;
import um.tesoreria.core.hexagonal.consultas.domain.ports.in.ConsolidadoEmisionUseCase;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.ConsolidadoCatalogoGateway;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.CuotaActivaRepository;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Replica el "Consolidado de Emisión de Chequeras" del legacy:
 * <ul>
 *   <li>toma las cuotas activas del período ({@code mes}/{@code anho});</li>
 *   <li>agrupa por facultad, lectivo, tipo de chequera y sede;</li>
 *   <li>suma lo emitido ({@code importe1}) y lo cobrado dentro del plazo
 *       ({@code fecha_pago - vencimiento1 <= plazo});</li>
 *   <li>una cuota sin pago no cuenta como cobrada.</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class ConsolidadoEmisionUseCaseImpl implements ConsolidadoEmisionUseCase {

    private final CuotaActivaRepository cuotaActivaRepository;
    private final ConsolidadoCatalogoGateway catalogoGateway;

    @Override
    public List<ConsolidadoEmisionChequera> consolidar(Integer anho, Integer mes, Integer plazo) {
        int diasPlazo = plazo == null ? 0 : plazo;
        List<CuotaActiva> cuotas = cuotaActivaRepository.findAllByMesAndAnho(mes, anho);
        if (cuotas.isEmpty()) {
            return List.of();
        }

        Map<Integer, String> facultades = catalogoGateway.facultadesNombres();
        Map<Integer, String> lectivos = catalogoGateway.lectivosNombres();
        Map<Integer, String> tipos = catalogoGateway.tiposChequeraNombres();
        Map<Integer, String> sedes = catalogoGateway.geograficasNombres();

        Map<Clave, Acumulador> acumulados = new LinkedHashMap<>();
        for (CuotaActiva cuota : cuotas) {
            Clave clave = new Clave(cuota.getFacultadId(), cuota.getLectivoId(),
                    cuota.getTipoChequeraId(), cuota.getGeograficaId());
            acumulados.computeIfAbsent(clave, k -> new Acumulador()).agregar(cuota, diasPlazo);
        }

        List<ConsolidadoEmisionChequera> filas = new ArrayList<>();
        for (Map.Entry<Clave, Acumulador> entrada : acumulados.entrySet()) {
            Clave clave = entrada.getKey();
            Acumulador acumulador = entrada.getValue();
            filas.add(ConsolidadoEmisionChequera.builder()
                    .facultadId(clave.facultadId())
                    .facultadNombre(facultades.getOrDefault(clave.facultadId(), ""))
                    .lectivoId(clave.lectivoId())
                    .lectivoNombre(lectivos.getOrDefault(clave.lectivoId(), ""))
                    .tipoChequeraId(clave.tipoChequeraId())
                    .tipoChequeraNombre(tipos.getOrDefault(clave.tipoChequeraId(), ""))
                    .geograficaId(clave.geograficaId())
                    .geograficaNombre(sedes.getOrDefault(clave.geograficaId(), ""))
                    .emitidas(acumulador.emitidas)
                    .totalEmitido(acumulador.totalEmitido)
                    .cobradas(acumulador.cobradas)
                    .totalCobrado(acumulador.totalCobrado)
                    .build());
        }

        filas.sort(Comparator
                .comparing(ConsolidadoEmisionChequera::getFacultadId, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(ConsolidadoEmisionChequera::getLectivoId, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(ConsolidadoEmisionChequera::getTipoChequeraId, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(ConsolidadoEmisionChequera::getGeograficaId, Comparator.nullsLast(Integer::compareTo)));
        return filas;
    }

    private record Clave(Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer geograficaId) {
    }

    private static final class Acumulador {

        private long emitidas;
        private BigDecimal totalEmitido = BigDecimal.ZERO;
        private long cobradas;
        private BigDecimal totalCobrado = BigDecimal.ZERO;

        private void agregar(CuotaActiva cuota, int plazo) {
            emitidas++;
            if (cuota.getImporte1() != null) {
                totalEmitido = totalEmitido.add(cuota.getImporte1());
            }
            if (dentroDePlazo(cuota, plazo)) {
                cobradas++;
                if (cuota.getImportePago() != null) {
                    totalCobrado = totalCobrado.add(cuota.getImportePago());
                }
            }
        }

        private boolean dentroDePlazo(CuotaActiva cuota, int plazo) {
            if (cuota.getFechaPago() == null || cuota.getVencimiento1() == null) {
                return false;
            }
            return ChronoUnit.DAYS.between(cuota.getVencimiento1().toLocalDate(),
                    cuota.getFechaPago().toLocalDate()) <= plazo;
        }

    }

}
