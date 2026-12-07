package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.service.ArancelPorcentajeService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.model.LectivoCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCalculo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.service.PoliticaArancelariaElegibilidad;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cálculo puro de la P.A. automática.
 *
 * <p>Sólo toca el 3.er importe: lo sanea desde {@code importe3Original}, resuelve una referencia
 * (misma serie y producto → diseño del lectivo corriente → Arancel 50 % para Matrícula) y deja
 * {@code importe3 = max(saneado, referencia)}. No persiste ni toca importe1/2 ni vencimiento1/2.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaCalculoService {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);
    private static final BigDecimal MITAD = new BigDecimal("0.5");
    private static final int PRODUCTO_MATRICULA = 2;

    private final ArancelPorcentajeService arancelPorcentajeService;
    private final PoliticaArancelariaReferenciaService referenciaService;
    private final Map<String, BigDecimal> porcentajeCache = new ConcurrentHashMap<>();

    public PoliticaArancelariaCalculo calcular(ChequeraCuota cuota, ChequeraSerie serie,
                                               List<ChequeraCuota> cuotasAlternativa,
                                               PoliticaArancelariaContexto ctx) {
        BigDecimal beca = ReglasEmision.becaAplicable(serie.getBecaPorcentaje(), cuota.getProductoId());
        BigDecimal porcentaje = porcentaje(cuota, serie);

        BigDecimal original3 = cuota.getImporte3Original();
        BigDecimal saneado3 = (original3 != null && original3.signum() > 0)
                ? ReglasEmision.aplicarBecaYArancel(original3, beca, porcentaje)
                : nz(cuota.getImporte3());

        Referencia referencia = ctx.usarReferencia()
                ? resolverReferencia(cuota, serie, cuotasAlternativa, ctx, beca, porcentaje)
                : new Referencia(BigDecimal.ZERO, null, "SIN_REFERENCIA");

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

    private Referencia resolverReferencia(ChequeraCuota cuota, ChequeraSerie serie,
                                          List<ChequeraCuota> cuotasAlternativa,
                                          PoliticaArancelariaContexto ctx,
                                          BigDecimal beca, BigDecimal porcentaje) {
        // a. misma serie, mismo producto, primera cuota actual.
        Optional<ChequeraCuota> misma = cuotasAlternativa.stream()
                .filter(c -> !Objects.equals(c.cuotaKey(), cuota.cuotaKey()))
                .filter(c -> Objects.equals(c.getProductoId(), cuota.getProductoId()))
                .filter(c -> PoliticaArancelariaElegibilidad.esActual(
                        c.getVencimiento1(), c.getVencimiento2(), ctx.hoy()))
                .min(comparadorCuota());
        if (misma.isPresent()) {
            ChequeraCuota ref = misma.get();
            return new Referencia(valorReferenciaMismoProducto(ref, serie, beca),
                    ref.cuotaKey(), "MISMO_PRODUCTO");
        }

        // b. misma serie, cualquier producto (paridad legacy).
        Optional<ChequeraCuota> otra = cuotasAlternativa.stream()
                .filter(c -> !Objects.equals(c.cuotaKey(), cuota.cuotaKey()))
                .filter(c -> PoliticaArancelariaElegibilidad.esActual(
                        c.getVencimiento1(), c.getVencimiento2(), ctx.hoy()))
                .min(comparadorCuota());
        if (otra.isPresent()) {
            ChequeraCuota ref = otra.get();
            return new Referencia(valorReferenciaMismoProducto(ref, serie, beca),
                    ref.cuotaKey(), "LEGACY");
        }

        // c. diseño del lectivo corriente, mismo producto.
        Optional<LectivoCuota> diseno = referenciaService.mismoProducto(serie.getFacultadId(),
                ctx.lectivoId(), serie.getTipoChequeraId(), cuota.getProductoId(),
                cuota.getAlternativaId(), ctx.hoy());
        if (diseno.isPresent()) {
            LectivoCuota ref = diseno.get();
            return new Referencia(valorDiseno(ref, cuota, serie, beca, porcentaje),
                    claveDiseno(ref), "MISMO_PRODUCTO");
        }

        // d. diseño del lectivo corriente, Arancel (regla Matrícula → Arancel 50 %).
        if (Objects.equals(cuota.getProductoId(), PRODUCTO_MATRICULA)) {
            Optional<LectivoCuota> arancel = referenciaService.arancel(serie.getFacultadId(),
                    ctx.lectivoId(), serie.getTipoChequeraId(), cuota.getAlternativaId(), ctx.hoy());
            if (arancel.isPresent()) {
                LectivoCuota ref = arancel.get();
                BigDecimal base = nz(ref.getImporte1()).multiply(MITAD);
                BigDecimal becaMatricula = ReglasEmision.becaAplicable(beca, PRODUCTO_MATRICULA);
                BigDecimal valor = ReglasEmision.aplicarBecaYArancel(base, becaMatricula, porcentaje);
                return new Referencia(valor, claveDiseno(ref), "ARANCEL_50");
            }
        }

        return new Referencia(BigDecimal.ZERO, null, "SIN_REFERENCIA");
    }

    private BigDecimal valorReferenciaMismoProducto(ChequeraCuota referencia, ChequeraSerie serie,
                                                    BigDecimal beca) {
        BigDecimal original = referencia.getImporte1Original();
        if (original == null || original.signum() <= 0) {
            return nz(referencia.getImporte1());
        }
        BigDecimal becaReferencia = ReglasEmision.becaAplicable(beca, referencia.getProductoId());
        return ReglasEmision.aplicarBecaYArancel(original, becaReferencia,
                porcentaje(referencia, serie));
    }

    private BigDecimal valorDiseno(LectivoCuota referencia, ChequeraCuota cuota,
                                   ChequeraSerie serie, BigDecimal beca, BigDecimal porcentaje) {
        BigDecimal original = referencia.getImporte1();
        if (original == null || original.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal becaReferencia = ReglasEmision.becaAplicable(beca, referencia.getProductoId());
        BigDecimal porcentajeReferencia = Objects.equals(referencia.getProductoId(), cuota.getProductoId())
                ? porcentaje
                : porcentaje(referencia.getProductoId(), serie);
        return ReglasEmision.aplicarBecaYArancel(original, becaReferencia, porcentajeReferencia);
    }

    private BigDecimal porcentaje(ChequeraCuota cuota, ChequeraSerie serie) {
        Integer arancelTipoId = cuota.getArancelTipoId() != null
                ? cuota.getArancelTipoId() : serie.getArancelTipoId();
        return porcentaje(arancelTipoId, cuota.getProductoId());
    }

    private BigDecimal porcentaje(Integer productoId, ChequeraSerie serie) {
        return porcentaje(serie.getArancelTipoId(), productoId);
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

    private Comparator<ChequeraCuota> comparadorCuota() {
        return Comparator
                .comparing(ChequeraCuota::getVencimiento1, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ChequeraCuota::getProductoId, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ChequeraCuota::getCuotaId, Comparator.nullsLast(Comparator.naturalOrder()));
    }

    private String claveDiseno(LectivoCuota cuota) {
        return "diseno:" + cuota.getFacultadId() + "." + cuota.getLectivoId() + "."
                + cuota.getTipoChequeraId() + "." + cuota.getProductoId() + "."
                + cuota.getAlternativaId() + "." + cuota.getCuotaId();
    }

    private static BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private record Referencia(BigDecimal valor, String key, String regla) {
    }
}
