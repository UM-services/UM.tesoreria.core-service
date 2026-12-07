package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class PoliticaArancelariaElegibilidadTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 7);

    private ChequeraCuota.ChequeraCuotaBuilder cuota() {
        return ChequeraCuota.builder()
                .chequeraCuotaId(1L)
                .facultadId(3)
                .tipoChequeraId(2)
                .chequeraSerieId(18253L)
                .productoId(3)
                .alternativaId(1)
                .cuotaId(1)
                .vencimiento1(OffsetDateTime.parse("2026-10-10T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-10-20T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2026-11-05T00:00:00Z"))
                .importe1(new BigDecimal("100.00"))
                .importe2(new BigDecimal("110.00"))
                .importe3(new BigDecimal("120.00"))
                .pagado((byte) 0)
                .baja((byte) 0)
                .compensada((byte) 0);
    }

    @Test
    void aceptaCuotaVencidaImpaga() {
        assertThat(PoliticaArancelariaElegibilidad.esCandidata(cuota().build(), HOY)).isTrue();
    }

    @Test
    void rechazaPagadaBajaOCompensada() {
        assertThat(PoliticaArancelariaElegibilidad.esCandidata(cuota().pagado((byte) 1).build(), HOY)).isFalse();
        assertThat(PoliticaArancelariaElegibilidad.esCandidata(cuota().baja((byte) 1).build(), HOY)).isFalse();
        assertThat(PoliticaArancelariaElegibilidad.esCandidata(cuota().compensada((byte) 1).build(), HOY)).isFalse();
    }

    @Test
    void rechazaVencimiento3DeHoyOFuturoONulo() {
        assertThat(PoliticaArancelariaElegibilidad.esCandidata(
                cuota().vencimiento3(OffsetDateTime.parse("2026-12-07T00:00:00Z")).build(), HOY)).isFalse();
        assertThat(PoliticaArancelariaElegibilidad.esCandidata(
                cuota().vencimiento3(OffsetDateTime.parse("2026-12-08T00:00:00Z")).build(), HOY)).isFalse();
        assertThat(PoliticaArancelariaElegibilidad.esCandidata(
                cuota().vencimiento3(null).build(), HOY)).isFalse();
    }

    @Test
    void rechazaSinImporte() {
        assertThat(PoliticaArancelariaElegibilidad.esCandidata(
                cuota().importe1(BigDecimal.ZERO).build(), HOY)).isFalse();
    }

    @Test
    void validaOrdenDeFechas() {
        assertThat(PoliticaArancelariaElegibilidad.fechasOrdenadas(cuota().build())).isTrue();
        assertThat(PoliticaArancelariaElegibilidad.fechasOrdenadas(cuota()
                .vencimiento2(OffsetDateTime.parse("2026-10-01T00:00:00Z")).build())).isFalse();
        assertThat(PoliticaArancelariaElegibilidad.fechasOrdenadas(cuota()
                .vencimiento3(OffsetDateTime.parse("2026-10-15T00:00:00Z")).build())).isFalse();
    }

    @Test
    void validaOrdenDeImportesBase() {
        assertThat(PoliticaArancelariaElegibilidad.importesBaseOrdenados(cuota().build())).isTrue();
        assertThat(PoliticaArancelariaElegibilidad.importesBaseOrdenados(cuota()
                .importe2(new BigDecimal("90.00")).build())).isFalse();
    }

    @Test
    void consideraActualSoloVencimientosFuturos() {
        assertThat(PoliticaArancelariaElegibilidad.esActual(
                OffsetDateTime.parse("2026-12-10T00:00:00Z"), null, HOY)).isTrue();
        assertThat(PoliticaArancelariaElegibilidad.esActual(
                OffsetDateTime.parse("2026-11-10T00:00:00Z"),
                OffsetDateTime.parse("2026-12-10T00:00:00Z"), HOY)).isTrue();
        assertThat(PoliticaArancelariaElegibilidad.esActual(
                OffsetDateTime.parse("2026-11-10T00:00:00Z"),
                OffsetDateTime.parse("2026-12-07T00:00:00Z"), HOY)).isFalse();
    }
}
