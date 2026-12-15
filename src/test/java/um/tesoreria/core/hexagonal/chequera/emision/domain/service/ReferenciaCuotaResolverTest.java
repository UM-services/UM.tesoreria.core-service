package um.tesoreria.core.hexagonal.chequera.emision.domain.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuotaDiseno;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuotaReal;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SeleccionReferencia;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReferenciaCuotaResolverTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 11);
    private static final String FUTURO_1 = "2026-12-15T00:00:00Z";
    private static final String FUTURO_2 = "2026-12-31T00:00:00Z";
    private static final String PASADO_1 = "2025-12-10T00:00:00Z";
    private static final String PASADO_2 = "2025-12-31T00:00:00Z";

    private final ReferenciaCuotaResolver.PorcentajeProvider porcentaje =
            (arancelTipoId, productoId) -> Integer.valueOf(3).equals(productoId)
                    ? new BigDecimal("50") : new BigDecimal("100");

    private SeleccionReferencia seleccion(int productoId, int cuotaId, int arancelTipoId,
                                          int arancelTipoSerieId) {
        return new SeleccionReferencia(new BigDecimal("41795730"), 1, 2, 2, 1, 30871L,
                productoId, cuotaId, arancelTipoId, arancelTipoSerieId, BigDecimal.ZERO);
    }

    private ReferenciaCuotaReal real(long id, int productoId, int cuotaId,
                                     String vencimiento1, String vencimiento2,
                                     String importe1Original, String importe1,
                                     int arancelTipoId) {
        return new ReferenciaCuotaReal(id, 2, 2, 30871L, productoId, 1, cuotaId,
                OffsetDateTime.parse(vencimiento1), OffsetDateTime.parse(vencimiento2),
                new BigDecimal(importe1Original), new BigDecimal(importe1), arancelTipoId,
                BigDecimal.ZERO);
    }

    private ReferenciaCuotaDiseno diseno(int productoId, int cuotaId, String importe1) {
        return new ReferenciaCuotaDiseno(2, 37, 2, productoId, 1, cuotaId,
                OffsetDateTime.parse(FUTURO_1), OffsetDateTime.parse(FUTURO_2),
                new BigDecimal(importe1));
    }

    @Test
    void usaLaCuotaRealDeLaMismaSerieYProducto() {
        SeleccionReferencia seleccion = seleccion(3, 7, 2, 2);
        ReferenciaCuotaReal candidata = real(2L, 3, 8, FUTURO_1, FUTURO_2,
                "352000", "176000", 2);

        ReferenciaCuota referencia = ReferenciaCuotaResolver.resolver(seleccion,
                List.of(candidata), List.of(), HOY, porcentaje);

        assertThat(referencia.presente()).isTrue();
        assertThat(referencia.regla()).isEqualTo("MISMO_PRODUCTO");
        assertThat(referencia.origen()).isEqualTo("MISMA_SERIE");
        assertThat(referencia.key()).isEqualTo("2.2.30871.3.1.8");
        assertThat(referencia.valor()).isEqualByComparingTo("176000");
    }

    @Test
    void matriculaSinMatriculaUsaArancelDeLaMismaSerieAlCincuentaPorCiento() {
        SeleccionReferencia seleccion = seleccion(2, 2, 46, 46);
        ReferenciaCuotaReal arancel = new ReferenciaCuotaReal(10L, 2, 2, 30871L, 3, 1, 10,
                OffsetDateTime.parse(FUTURO_1), OffsetDateTime.parse(FUTURO_2),
                new BigDecimal("352000"), new BigDecimal("176000"), 46, BigDecimal.ZERO);

        ReferenciaCuota referencia = ReferenciaCuotaResolver.resolver(seleccion,
                List.of(arancel), List.of(), HOY,
                (arancelTipoId, productoId) -> Integer.valueOf(2).equals(productoId)
                        ? new BigDecimal("100") : new BigDecimal("50"));

        assertThat(referencia.regla()).isEqualTo("ARANCEL_50");
        assertThat(referencia.origen()).isEqualTo("MISMA_SERIE");
        assertThat(referencia.valor()).isEqualByComparingTo("176000");
    }

    @Test
    void noUsaOtroProductoDeLaMismaSerie() {
        SeleccionReferencia seleccion = seleccion(3, 7, 2, 2);
        ReferenciaCuotaReal matricula = real(2L, 2, 10, FUTURO_1, FUTURO_2,
                "149000", "149000", 2);

        ReferenciaCuota referencia = ReferenciaCuotaResolver.resolver(seleccion,
                List.of(matricula), List.of(), HOY, porcentaje);

        assertThat(referencia.presente()).isFalse();
    }

    @Test
    void unaCuotaRealConValorCeroSeDescartaYSeUsaElDiseno() {
        SeleccionReferencia seleccion = seleccion(3, 7, 2, 2);
        ReferenciaCuotaReal cero = real(2L, 3, 8, FUTURO_1, FUTURO_2, "0", "0", 2);

        ReferenciaCuota referencia = ReferenciaCuotaResolver.resolver(seleccion,
                List.of(cero), List.of(diseno(3, 10, "423000")), HOY, porcentaje);

        assertThat(referencia.regla()).isEqualTo("MISMO_PRODUCTO");
        assertThat(referencia.origen()).isEqualTo("DISENO");
        assertThat(referencia.key()).startsWith("diseno:");
        assertThat(referencia.valor()).isEqualByComparingTo("211500");
    }

    @Test
    void sinCuotaRealNiDisenoDevuelveSinReferencia() {
        ReferenciaCuota referencia = ReferenciaCuotaResolver.resolver(seleccion(3, 7, 2, 2),
                List.of(), List.of(), HOY, porcentaje);

        assertThat(referencia.presente()).isFalse();
        assertThat(referencia.regla()).isEqualTo("SIN_REFERENCIA");
        assertThat(referencia.valor()).isEqualByComparingTo("0");
    }

    @Test
    void noUsaLaCuotaSeleccionadaComoSuPropiaReferencia() {
        SeleccionReferencia seleccion = seleccion(3, 7, 2, 2);
        ReferenciaCuotaReal seleccionada = real(1L, 3, 7, FUTURO_1, FUTURO_2,
                "352000", "176000", 2);

        ReferenciaCuota referencia = ReferenciaCuotaResolver.resolver(seleccion,
                List.of(seleccionada), List.of(), HOY, porcentaje);

        assertThat(referencia.presente()).isFalse();
    }

    @Test
    void usaElDisenoDelLectivoCorrienteParaElMismoProducto() {
        ReferenciaCuota referencia = ReferenciaCuotaResolver.resolver(seleccion(3, 7, 2, 2),
                List.of(), List.of(diseno(3, 10, "423000")), HOY, porcentaje);

        assertThat(referencia.regla()).isEqualTo("MISMO_PRODUCTO");
        assertThat(referencia.origen()).isEqualTo("DISENO");
        assertThat(referencia.valor()).isEqualByComparingTo("211500");
    }

    @Test
    void elDisenoArancelParaMatriculaAplicaElCincuentaPorCiento() {
        ReferenciaCuota referencia = ReferenciaCuotaResolver.resolver(seleccion(2, 2, 2, 2),
                List.of(), List.of(diseno(3, 10, "423000")), HOY, porcentaje);

        assertThat(referencia.regla()).isEqualTo("ARANCEL_50");
        assertThat(referencia.origen()).isEqualTo("DISENO");
        assertThat(referencia.valor()).isEqualByComparingTo("211500");
    }

    @Test
    void elDisenoUsaElArancelTipoDeLaCuotaSeleccionada() {
        SeleccionReferencia seleccion = seleccion(3, 7, 46, 46);

        ReferenciaCuota referencia = ReferenciaCuotaResolver.resolver(seleccion,
                List.of(), List.of(diseno(3, 10, "352000")), HOY,
                (arancelTipoId, productoId) -> Integer.valueOf(46).equals(arancelTipoId)
                        ? new BigDecimal("50") : new BigDecimal("100"));

        assertThat(referencia.valor()).isEqualByComparingTo("176000");
    }

    @Test
    void unaCuotaVencidaNoSeUsaComoReferencia() {
        SeleccionReferencia seleccion = seleccion(3, 7, 2, 2);
        ReferenciaCuotaReal vencida = real(2L, 3, 8, PASADO_1, PASADO_2,
                "352000", "176000", 2);

        ReferenciaCuota referencia = ReferenciaCuotaResolver.resolver(seleccion,
                List.of(vencida), List.of(diseno(3, 10, "423000")), HOY, porcentaje);

        assertThat(referencia.origen()).isEqualTo("DISENO");
        assertThat(referencia.valor()).isEqualByComparingTo("211500");
    }
}
