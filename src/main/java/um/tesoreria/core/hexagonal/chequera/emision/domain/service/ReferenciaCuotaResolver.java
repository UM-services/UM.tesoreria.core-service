package um.tesoreria.core.hexagonal.chequera.emision.domain.service;

import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuotaDiseno;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuotaReal;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SeleccionReferencia;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Selección pura de la cuota de referencia de la P.A.
 *
 * <p>La referencia sale de la <b>misma serie real</b> (mismo producto; para Matrícula, 50 % del
 * Arancel si no hay Matrícula). Sólo si la misma serie no tiene una cuota actual se usa el diseño
 * del lectivo corriente, con la misma regla de producto. No se busca otra chequera del alumno ni
 * se cae a "cualquier producto".</p>
 */
public final class ReferenciaCuotaResolver {

    public static final String REGLA_MISMO_PRODUCTO = "MISMO_PRODUCTO";
    public static final String REGLA_ARANCEL_50 = "ARANCEL_50";

    public static final String ORIGEN_MISMA_SERIE = "MISMA_SERIE";
    public static final String ORIGEN_DISENO = "DISENO";
    public static final String ORIGEN_DISENO_MANUAL = "DISENO_MANUAL";

    private static final BigDecimal MITAD = new BigDecimal("0.5");
    private static final int PRODUCTO_MATRICULA = 2;
    private static final int PRODUCTO_ARANCEL = 3;

    private ReferenciaCuotaResolver() {
    }

    @FunctionalInterface
    public interface PorcentajeProvider {
        BigDecimal porcentaje(Integer arancelTipoId, Integer productoId);
    }

    public static ReferenciaCuota resolver(SeleccionReferencia seleccion,
                                           List<ReferenciaCuotaReal> cuotasMismaSerie,
                                           List<ReferenciaCuotaDiseno> disenoLectivoCorriente,
                                           LocalDate hoy,
                                           PorcentajeProvider porcentaje) {
        return resolver(seleccion, cuotasMismaSerie, disenoLectivoCorriente, hoy, porcentaje,
                ORIGEN_DISENO);
    }

    public static ReferenciaCuota resolver(SeleccionReferencia seleccion,
                                           List<ReferenciaCuotaReal> cuotasMismaSerie,
                                           List<ReferenciaCuotaDiseno> disenoLectivoCorriente,
                                           LocalDate hoy,
                                           PorcentajeProvider porcentaje,
                                           String origenDiseno) {
        // 1. Misma serie real, mismo producto.
        Optional<ReferenciaCuota> referencia = reales(cuotasMismaSerie, seleccion, hoy, porcentaje,
                cuota -> Objects.equals(cuota.productoId(), seleccion.productoId()),
                REGLA_MISMO_PRODUCTO);
        if (referencia.isPresent()) {
            return referencia.get();
        }

        // 2. Misma serie real, Matrícula sin Matrícula: 50 % del Arancel.
        if (esMatricula(seleccion)) {
            referencia = reales(cuotasMismaSerie, seleccion, hoy, porcentaje,
                    cuota -> Objects.equals(cuota.productoId(), PRODUCTO_ARANCEL),
                    REGLA_ARANCEL_50);
            if (referencia.isPresent()) {
                return referencia.get();
            }
        }

        // 3. Diseño del lectivo corriente, mismo producto.
        referencia = disenos(disenoLectivoCorriente, seleccion, hoy, porcentaje,
                diseno -> Objects.equals(diseno.productoId(), seleccion.productoId()),
                REGLA_MISMO_PRODUCTO, origenDiseno);
        if (referencia.isPresent()) {
            return referencia.get();
        }

        // 4. Diseño del lectivo corriente, Matrícula sin Matrícula: 50 % del Arancel.
        if (esMatricula(seleccion)) {
            referencia = disenos(disenoLectivoCorriente, seleccion, hoy, porcentaje,
                    diseno -> Objects.equals(diseno.productoId(), PRODUCTO_ARANCEL),
                    REGLA_ARANCEL_50, origenDiseno);
            if (referencia.isPresent()) {
                return referencia.get();
            }
        }

        return ReferenciaCuota.sinReferencia();
    }

    private static Optional<ReferenciaCuota> reales(List<ReferenciaCuotaReal> cuotas,
                                                     SeleccionReferencia seleccion,
                                                     LocalDate hoy,
                                                     PorcentajeProvider porcentaje,
                                                     Predicate<ReferenciaCuotaReal> filtro,
                                                     String regla) {
        if (cuotas == null || cuotas.isEmpty()) {
            return Optional.empty();
        }
        return cuotas.stream()
                .filter(cuota -> !esSeleccionada(cuota, seleccion))
                .filter(cuota -> esActual(cuota.vencimiento1(), cuota.vencimiento2(), hoy))
                .filter(filtro)
                .sorted(comparadorReal())
                .map(cuota -> new ReferenciaCuota(cuota.chequeraCuotaId(), cuota.key(), regla,
                        ORIGEN_MISMA_SERIE, valorReal(cuota, seleccion, porcentaje)))
                .filter(referencia -> referencia.valor().signum() > 0)
                .findFirst();
    }

    private static Optional<ReferenciaCuota> disenos(List<ReferenciaCuotaDiseno> cuotas,
                                                      SeleccionReferencia seleccion,
                                                      LocalDate hoy,
                                                      PorcentajeProvider porcentaje,
                                                      Predicate<ReferenciaCuotaDiseno> filtro,
                                                      String regla,
                                                      String origen) {
        if (cuotas == null || cuotas.isEmpty()) {
            return Optional.empty();
        }
        return cuotas.stream()
                .filter(cuota -> Objects.equals(cuota.alternativaId(), seleccion.alternativaId()))
                .filter(cuota -> esActual(cuota.vencimiento1(), cuota.vencimiento2(), hoy))
                .filter(filtro)
                .sorted(comparadorDiseno())
                .map(cuota -> new ReferenciaCuota(null, cuota.key(), regla, origen,
                        valorDiseno(cuota, seleccion, porcentaje)))
                .filter(referencia -> referencia.valor().signum() > 0)
                .findFirst();
    }

    private static BigDecimal valorReal(ReferenciaCuotaReal referencia, SeleccionReferencia seleccion,
                                        PorcentajeProvider porcentaje) {
        if (esMatricula(seleccion) && Objects.equals(referencia.productoId(), PRODUCTO_ARANCEL)) {
            BigDecimal base = nz(referencia.importe1Original()).multiply(MITAD);
            BigDecimal beca = ReglasEmision.becaAplicable(seleccion.becaPorcentaje(), PRODUCTO_MATRICULA);
            return ReglasEmision.aplicarBecaYArancel(base, beca,
                    porcentaje.porcentaje(seleccion.arancelTipoSeleccionado(), PRODUCTO_MATRICULA));
        }
        BigDecimal original = referencia.importe1Original();
        if (original == null || original.signum() <= 0) {
            original = referencia.importe1();
        }
        if (original == null || original.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal beca = ReglasEmision.becaAplicable(referencia.becaPorcentaje(),
                referencia.productoId());
        return ReglasEmision.aplicarBecaYArancel(original, beca,
                porcentaje.porcentaje(referencia.arancelTipoId(), referencia.productoId()));
    }

    private static BigDecimal valorDiseno(ReferenciaCuotaDiseno diseno, SeleccionReferencia seleccion,
                                          PorcentajeProvider porcentaje) {
        if (esMatricula(seleccion) && Objects.equals(diseno.productoId(), PRODUCTO_ARANCEL)) {
            BigDecimal base = nz(diseno.importe1()).multiply(MITAD);
            BigDecimal beca = ReglasEmision.becaAplicable(seleccion.becaPorcentaje(), PRODUCTO_MATRICULA);
            return ReglasEmision.aplicarBecaYArancel(base, beca,
                    porcentaje.porcentaje(seleccion.arancelTipoSeleccionado(), PRODUCTO_MATRICULA));
        }
        BigDecimal original = diseno.importe1();
        if (original == null || original.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal beca = ReglasEmision.becaAplicable(seleccion.becaPorcentaje(), diseno.productoId());
        return ReglasEmision.aplicarBecaYArancel(original, beca,
                porcentaje.porcentaje(seleccion.arancelTipoSeleccionado(), diseno.productoId()));
    }

    private static boolean esSeleccionada(ReferenciaCuotaReal cuota, SeleccionReferencia seleccion) {
        return Objects.equals(cuota.key(), seleccion.selectedKey());
    }

    private static boolean esActual(OffsetDateTime vencimiento1, OffsetDateTime vencimiento2,
                                    LocalDate hoy) {
        return (vencimiento1 != null && vencimiento1.toLocalDate().isAfter(hoy))
                || (vencimiento2 != null && !vencimiento2.toLocalDate().isBefore(hoy));
    }

    private static boolean esMatricula(SeleccionReferencia seleccion) {
        return Objects.equals(seleccion.productoId(), PRODUCTO_MATRICULA);
    }

    private static Comparator<ReferenciaCuotaReal> comparadorReal() {
        return Comparator
                .comparing(ReferenciaCuotaReal::vencimiento1,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ReferenciaCuotaReal::productoId,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ReferenciaCuotaReal::cuotaId,
                        Comparator.nullsLast(Comparator.naturalOrder()));
    }

    private static Comparator<ReferenciaCuotaDiseno> comparadorDiseno() {
        return Comparator
                .comparing(ReferenciaCuotaDiseno::vencimiento1,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(ReferenciaCuotaDiseno::cuotaId,
                        Comparator.nullsLast(Comparator.naturalOrder()));
    }

    private static BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
