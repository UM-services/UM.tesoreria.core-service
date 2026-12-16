package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.TrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.PagoFacturableRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.TrabajoFacturacionRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

/** Encola pagos facturables sin factura en la cola persistente, en páginas livianas de IDs. */
@Service
@RequiredArgsConstructor
@Slf4j
public class DetectorFacturacionService {

    private static final int PAGE_SIZE = 200;

    private final TrabajoFacturacionRepository trabajos;
    private final PagoFacturableRepository pagos;
    private final FacturacionElectronicaAutomaticaProperties properties;
    private final Clock clock;

    public int detectarReciente() {
        OffsetDateTime ahora = ahoraUtc();
        OffsetDateTime desde = ahora.minusDays(properties.getDiasDeteccion());
        OffsetDateTime hasta = ahora.plusDays(1);
        return detectarVentana(desde, hasta, properties.getLoteWorker() * 5);
    }

    public int detectarReconciliacion() {
        OffsetDateTime ahora = ahoraUtc();
        OffsetDateTime desde = ahora.minusDays(properties.getDiasReconciliacion());
        OffsetDateTime hasta = ahora.plusDays(1);
        return detectarVentana(desde, hasta, properties.getLoteWorker() * 10);
    }

    public int backfill(LocalDate fechaDesde, LocalDate fechaHasta, Integer limite) {
        OffsetDateTime ahora = ahoraUtc();
        LocalDate hoy = LocalDate.now(clock);
        LocalDate desde = fechaDesde != null ? fechaDesde : hoy.minusDays(properties.getDiasReconciliacion());
        LocalDate hasta = fechaHasta != null ? fechaHasta : hoy;
        if (hasta.isBefore(desde)) {
            throw new IllegalArgumentException("fechaHasta debe ser posterior o igual a fechaDesde");
        }
        int maximo = limite == null ? 500 : Math.max(1, limite);
        OffsetDateTime inicio = desde.atStartOfDay(ZoneOffset.UTC).toOffsetDateTime();
        OffsetDateTime fin = hasta.plusDays(1).atStartOfDay(ZoneOffset.UTC).toOffsetDateTime();
        return detectarVentana(inicio, fin, maximo);
    }

    public int detectarVentana(OffsetDateTime desde, OffsetDateTime hasta, int limite) {
        if (limite <= 0) {
            return 0;
        }
        OffsetDateTime ahora = ahoraUtc();
        int creados = 0;
        Long afterId = null;
        while (creados < limite) {
            int pedir = Math.min(PAGE_SIZE, limite - creados);
            List<Long> ids = pagos.findCandidatos(desde, hasta, properties.getTipoPagoMinimo(), afterId, pedir);
            if (ids == null || ids.isEmpty()) {
                break;
            }
            for (Long id : ids) {
                if (id == null || trabajos.existsByChequeraPagoId(id)) {
                    continue;
                }
                trabajos.save(TrabajoFacturacion.builder()
                        .chequeraPagoId(id)
                        .estado(EstadoTrabajoFacturacion.PENDIENTE)
                        .proximoIntento(ahora)
                        .build());
                creados++;
                if (creados >= limite) {
                    break;
                }
            }
            afterId = ids.getLast();
            if (ids.size() < pedir) {
                break;
            }
        }
        if (creados > 0) {
            log.info("Facturación automática: {} trabajo(s) encolado(s)", creados);
        }
        return creados;
    }

    private OffsetDateTime ahoraUtc() {
        return OffsetDateTime.now(clock).withOffsetSameInstant(ZoneOffset.UTC);
    }
}
