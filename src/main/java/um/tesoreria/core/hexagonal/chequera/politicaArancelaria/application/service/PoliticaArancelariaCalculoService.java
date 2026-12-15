package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.service.ArancelPorcentajeService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.emision.application.service.CuotaReferenciaService;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SeleccionReferencia;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCalculo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cálculo puro de la P.A. automática.
 *
 * <p>Sólo toca el 3.er importe: lo sanea desde {@code importe3Original} y le aplica el piso de la
 * referencia resuelta por {@link CuotaReferenciaService} (cuota real del alumno y fallback al
 * diseño del lectivo corriente). No persiste ni toca importe1/2 ni vencimiento1/2.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaCalculoService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final ArancelPorcentajeService arancelPorcentajeService;
    private final CuotaReferenciaService cuotaReferenciaService;
    private final Map<String, BigDecimal> porcentajeCache = new ConcurrentHashMap<>();

    public PoliticaArancelariaCalculo calcular(ChequeraCuota cuota, ChequeraSerie serie,
                                               PoliticaArancelariaContexto ctx) {
        BigDecimal beca = ReglasEmision.becaAplicable(serie.getBecaPorcentaje(), cuota.getProductoId());
        BigDecimal porcentaje = porcentaje(cuota, serie);

        BigDecimal original3 = cuota.getImporte3Original();
        BigDecimal saneado3 = (original3 != null && original3.signum() > 0)
                ? ReglasEmision.aplicarBecaYArancel(original3, beca, porcentaje)
                : nz(cuota.getImporte3());

        ReferenciaCuota referencia = ctx.usarReferencia()
                ? cuotaReferenciaService.resolver(seleccion(cuota, serie), ctx.hoy(), ctx.lectivoId())
                : ReferenciaCuota.sinReferencia();

        BigDecimal importe3 = ReglasEmision.redondear2(saneado3.max(referencia.valor()));
        String regla = referencia.regla();

        // Si el saneamiento dejaría el 3.º por debajo del 2.º, se conserva el importe
        // registrado (siempre que respete el orden). La fecha igual se renueva.
        BigDecimal importe2 = nz(cuota.getImporte2());
        if (importe3.compareTo(importe2) < 0) {
            BigDecimal registrado = nz(cuota.getImporte3());
            if (registrado.compareTo(importe2) >= 0) {
                importe3 = ReglasEmision.redondear2(registrado);
                regla = "IMPORTE_REGISTRADO";
            }
        }

        OffsetDateTime vencimiento3 = ctx.hoy().atStartOfDay().atOffset(ZoneOffset.UTC)
                .plusDays(ctx.plazoDias());

        return new PoliticaArancelariaCalculo(saneado3, referencia.valor(), importe3, vencimiento3,
                referencia.key(), regla);
    }

    private SeleccionReferencia seleccion(ChequeraCuota cuota, ChequeraSerie serie) {
        Integer alternativaId = cuota.getAlternativaId() != null
                ? cuota.getAlternativaId() : serie.getAlternativaId();
        return new SeleccionReferencia(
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

    private BigDecimal porcentaje(ChequeraCuota cuota, ChequeraSerie serie) {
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
        try {
            BigDecimal porcentaje = arancelPorcentajeService
                    .findByUnique(arancelTipoId, productoId).getPorcentaje();
            return porcentaje == null ? CIEN : porcentaje;
        } catch (RuntimeException e) {
            log.warn("P.A. - sin arancel_porcentaje para {}.{}; se usa 100", arancelTipoId, productoId);
            return CIEN;
        }
    }

    public void limpiarCache() {
        porcentajeCache.clear();
    }

    private static BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
