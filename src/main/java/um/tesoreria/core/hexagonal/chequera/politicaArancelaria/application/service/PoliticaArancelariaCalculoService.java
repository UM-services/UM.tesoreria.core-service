package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCalculo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaReferencia;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSeleccion;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSerie;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCalculoGateway;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.service.PoliticaArancelariaReglas;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cálculo puro de la P.A. automática.
 *
 * <p>Sólo toca el 3.er importe: lo sanea desde {@code importe3Original} y le aplica el piso de la
 * referencia resuelta por el gateway de cuota de referencia (cuota real del alumno y fallback al
 * diseño del lectivo corriente). No persiste ni toca importe1/2 ni vencimiento1/2.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaCalculoService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);
    private static final String REGLA_IMPORTE_CONSERVADO = "IMPORTE_CONSERVADO";
    private static final String REGLA_IMPORTE_REGISTRADO = "IMPORTE_REGISTRADO";

    private final PoliticaArancelariaCalculoGateway calculoGateway;
    private final Map<String, BigDecimal> porcentajeCache = new ConcurrentHashMap<>();

    public PoliticaArancelariaCalculo calcular(PoliticaArancelariaCuota cuota, PoliticaArancelariaSerie serie,
                                               PoliticaArancelariaContexto ctx) {
        BigDecimal beca = PoliticaArancelariaReglas.becaAplicable(serie.getBecaPorcentaje(), cuota.getProductoId());
        BigDecimal porcentaje = porcentaje(cuota, serie);

        BigDecimal original3 = cuota.getImporte3Original();
        BigDecimal saneado3 = (original3 != null && original3.signum() > 0)
                ? PoliticaArancelariaReglas.aplicarBecaYArancel(original3, beca, porcentaje)
                : nz(cuota.getImporte3());

        PoliticaArancelariaReferencia referencia = ctx.usarReferencia()
                ? calculoGateway.resolver(seleccion(cuota, serie), ctx.hoy(), ctx.lectivoId())
                : PoliticaArancelariaReferencia.sinReferencia();

        BigDecimal importe3 = PoliticaArancelariaReglas.redondear2(saneado3.max(referencia.valor()));
        String regla = referencia.regla();
        BigDecimal registrado = PoliticaArancelariaReglas.redondear2(nz(cuota.getImporte3()));

        // Sin referencia, si el saneado dejaría el 3.º por debajo del importe ya registrado,
        // se conserva el registrado y sólo se renueva la fecha.
        if (!referencia.presente() && importe3.compareTo(registrado) < 0) {
            importe3 = registrado;
            regla = REGLA_IMPORTE_CONSERVADO;
        }

        // Si el saneamiento dejaría el 3.º por debajo del 2.º, se conserva el importe
        // registrado (siempre que respete el orden). La fecha igual se renueva.
        BigDecimal importe2 = nz(cuota.getImporte2());
        if (importe3.compareTo(importe2) < 0) {
            if (registrado.compareTo(importe2) >= 0) {
                importe3 = registrado;
                regla = REGLA_IMPORTE_REGISTRADO;
            }
        }

        OffsetDateTime vencimiento3 = ctx.hoy().atStartOfDay().atOffset(ZoneOffset.UTC)
                .plusDays(ctx.plazoDias());

        return new PoliticaArancelariaCalculo(saneado3, referencia.valor(), importe3, vencimiento3,
                referencia.key(), regla);
    }

    private PoliticaArancelariaSeleccion seleccion(PoliticaArancelariaCuota cuota, PoliticaArancelariaSerie serie) {
        Integer alternativaId = cuota.getAlternativaId() != null
                ? cuota.getAlternativaId() : serie.getAlternativaId();
        return new PoliticaArancelariaSeleccion(
                serie.getPersonaId(),
                serie.getDocumentoId(),
                serie.getFacultadId(),
                serie.getTipoChequeraId(),
                alternativaId,
                cuota.getChequeraSerieId(),
                cuota.getProductoId(),
                cuota.getCuotaId(),
                cuota.getArancelTipoId(),
                serie.getArancelTipoId(),
                nz(serie.getBecaPorcentaje()));
    }

    private BigDecimal porcentaje(PoliticaArancelariaCuota cuota, PoliticaArancelariaSerie serie) {
        Integer arancelTipoId = cuota.getArancelTipoId() != null
                ? cuota.getArancelTipoId() : serie.getArancelTipoId();
        return porcentaje(arancelTipoId, cuota.getProductoId());
    }

    private BigDecimal porcentaje(Integer arancelTipoId, Integer productoId) {
        if (arancelTipoId == null || productoId == null) {
            return CIEN;
        }
        return porcentajeCache.computeIfAbsent(arancelTipoId + "-" + productoId,
                ignored -> consultarPorcentaje(arancelTipoId, productoId));
    }

    private BigDecimal consultarPorcentaje(Integer arancelTipoId, Integer productoId) {
        return calculoGateway.findPorcentaje(arancelTipoId, productoId)
                .filter(porcentaje -> porcentaje != null)
                .orElseGet(() -> {
                    log.warn("P.A. - sin arancel_porcentaje para {}.{}; se usa 100", arancelTipoId, productoId);
                    return CIEN;
                });
    }

    public void limpiarCache() {
        porcentajeCache.clear();
    }

    private static BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
