package um.tesoreria.core.hexagonal.mercadoPagoContext.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.VencimientoMercadoPago;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ConsistenciaCuotaContextoPolicyTest {

    private final ConsistenciaCuotaContextoPolicy policy = new ConsistenciaCuotaContextoPolicy();

    private static final OffsetDateTime FECHA = OffsetDateTime.parse("2026-12-10T00:00:00Z");
    private static final BigDecimal IMPORTE = new BigDecimal("130.0000");

    @Test
    void esConsistenteConElMismoInstanteYDistintoOffset() {
        var contexto = contexto(OffsetDateTime.parse("2026-12-09T21:00:00-03:00"), new BigDecimal("130"));

        assertThat(policy.esConsistente(contexto, destino(FECHA, IMPORTE))).isTrue();
    }

    @Test
    void esConsistenteAunqueCambieLaEscalaDelImporte() {
        var contexto = contexto(FECHA, new BigDecimal("130"));

        assertThat(policy.esConsistente(contexto, destino(FECHA, IMPORTE))).isTrue();
    }

    @Test
    void esInconsistenteSiCambiaLaFecha() {
        var contexto = contexto(FECHA.minusDays(1), IMPORTE);

        assertThat(policy.esConsistente(contexto, destino(FECHA, IMPORTE))).isFalse();
    }

    @Test
    void esInconsistenteSiCambiaElImporte() {
        var contexto = contexto(FECHA, new BigDecimal("120"));

        assertThat(policy.esConsistente(contexto, destino(FECHA, IMPORTE))).isFalse();
    }

    @Test
    void esInconsistenteSiQuedoMarcadoPendienteAunqueCoincidanLosValores() {
        var contexto = contexto(FECHA, IMPORTE);
        contexto.setChanged((byte) 1);

        assertThat(policy.esConsistente(contexto, destino(FECHA, IMPORTE))).isFalse();
    }

    @Test
    void esInconsistenteSiFaltaUnDato() {
        assertThat(policy.esConsistente(contexto(null, IMPORTE), destino(FECHA, IMPORTE))).isFalse();
        assertThat(policy.esConsistente(contexto(FECHA, null), destino(FECHA, IMPORTE))).isFalse();
        assertThat(policy.esConsistente(contexto(FECHA, IMPORTE), null)).isFalse();
        assertThat(policy.esConsistente(null, destino(FECHA, IMPORTE))).isFalse();
    }

    @Test
    void destinoVigenteSoloSiLaFechaNoQuedoEnElPasado() {
        var hoy = OffsetDateTime.parse("2026-12-08T00:00:00Z");

        assertThat(policy.destinoVigente(destino(FECHA, IMPORTE), hoy)).isTrue();
        assertThat(policy.destinoVigente(destino(hoy, IMPORTE), hoy)).isTrue();
        assertThat(policy.destinoVigente(destino(hoy.minusDays(1), IMPORTE), hoy)).isFalse();
        assertThat(policy.destinoVigente(destino(FECHA, null), hoy)).isFalse();
        assertThat(policy.destinoVigente(destino(FECHA, BigDecimal.ZERO), hoy)).isFalse();
        assertThat(policy.destinoVigente(destino(FECHA, new BigDecimal("-1")), hoy)).isFalse();
        assertThat(policy.destinoVigente(null, hoy)).isFalse();
    }

    private MercadoPagoContext contexto(OffsetDateTime fecha, BigDecimal importe) {
        return MercadoPagoContext.builder()
                .mercadoPagoContextId(77L)
                .chequeraCuotaId(10L)
                .fechaVencimiento(fecha)
                .importe(importe)
                .changed((byte) 0)
                .activo((byte) 1)
                .build();
    }

    private VencimientoMercadoPago destino(OffsetDateTime fecha, BigDecimal importe) {
        return new VencimientoMercadoPago(fecha, importe);
    }

}
