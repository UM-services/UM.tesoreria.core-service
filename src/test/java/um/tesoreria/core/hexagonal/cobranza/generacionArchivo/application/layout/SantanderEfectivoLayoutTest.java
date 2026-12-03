package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CuotaDeuda;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.FilaPublicacionSantander;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class SantanderEfectivoLayoutTest {

    private static final OffsetDateTime HOY = OffsetDateTime.parse("2026-03-01T00:00:00Z");
    private static final OffsetDateTime VENC1 = OffsetDateTime.parse("2026-03-15T00:00:00Z");

    private CuotaDeuda.CuotaDeudaBuilder cuota() {
        return CuotaDeuda.builder()
                .facultadId(6)
                .tipoChequeraId(2)
                .chequeraSerieId(123L)
                .productoId(1)
                .alternativaId(1)
                .cuotaId(1)
                .mes(3)
                .anho(2026)
                .personaNombre("Núñez Peña, José María")
                .vencimiento1(VENC1)
                .importe1(new BigDecimal("123.45"))
                .vencimiento2(VENC1.plusDays(10))
                .importe2(new BigDecimal("150.00"));
    }

    @Test
    void armaLaFilaDeAltaDeUnaFactura() {
        FilaPublicacionSantander fila = SantanderEfectivoLayout.fila(cuota().build(), "20457193658", "45719365");

        assertThat(fila.nombre()).isEqualTo("NUNEZ PENA JOSE MARIA");
        assertThat(fila.cuit()).isEqualTo("20457193658");
        assertThat(fila.numeroCliente()).isEqualTo("45719365");
        assertThat(fila.tipoDocumento()).isEqualTo("FC");
        assertThat(fila.identificacion()).isEqualTo("060020012301101").hasSize(15);
        assertThat(fila.vencimiento1()).isEqualTo("15/03/2026");
        assertThat(fila.importe1()).isEqualByComparingTo("123.45");
        assertThat(fila.vencimiento2()).isEqualTo("25/03/2026");
        assertThat(fila.importe2()).isEqualByComparingTo("150.00");
        assertThat(fila.observaciones()).isEqualTo("03/2026");
        assertThat(fila.operacion()).isEqualTo("Alta");
    }

    @Test
    void usaElMismoIdentificadorDeFacturaQuePmc() {
        CuotaDeuda cuota = cuota().build();

        assertThat(FacturacionLayout.detalle(cuota).substring(20, 35))
                .isEqualTo(SantanderEfectivoLayout.fila(cuota, "20457193658", "1").identificacion());
    }

    @Test
    void omiteElSegundoVencimientoSiNoEsPosteriorAlPrimeroOSiNoTieneImporte() {
        FilaPublicacionSantander igual = SantanderEfectivoLayout.fila(
                cuota().vencimiento2(VENC1).build(), "20457193658", "1");
        FilaPublicacionSantander sinImporte = SantanderEfectivoLayout.fila(
                cuota().importe2(null).build(), "20457193658", "1");
        FilaPublicacionSantander sinFecha = SantanderEfectivoLayout.fila(
                cuota().vencimiento2(null).build(), "20457193658", "1");

        assertThat(igual.vencimiento2()).isNull();
        assertThat(igual.importe2()).isNull();
        assertThat(sinImporte.vencimiento2()).isNull();
        assertThat(sinFecha.importe2()).isNull();
    }

    @Test
    void recortaElNombreATreintaCaracteres() {
        String nombre = SantanderEfectivoLayout.fila(
                cuota().personaNombre("Fernandez de la Vega Montenegro, Maria Alejandra").build(),
                "20457193658", "1").nombre();

        assertThat(nombre).hasSizeLessThanOrEqualTo(30).startsWith("FERNANDEZ DE LA VEGA");
    }

    @Test
    void quitaCaracteresEspecialesDelNombre() {
        assertThat(SantanderEfectivoLayout.limpiarTexto("O'Brien & Hijos, S.A. (ex-Lopez)", 30))
                .isEqualTo("O BRIEN HIJOS S A EX LOPEZ");
        assertThat(SantanderEfectivoLayout.limpiarTexto(null, 30)).isEmpty();
    }

    @Test
    void publicaLasCuotasNoPagadasNiDeBajaIncluidasLasDePeriodosPasados() {
        assertThat(SantanderEfectivoLayout.motivoExclusion(cuota().build())).isNull();
        assertThat(SantanderEfectivoLayout.motivoExclusion(
                cuota().vencimiento1(HOY.minusYears(1)).build())).isNull();
        assertThat(SantanderEfectivoLayout.motivoExclusion(cuota().pagado((byte) 0).baja((byte) 0).build()))
                .isNull();
    }

    @Test
    void excluyeLasCuotasPagadasDeBajaOSinImporte() {
        assertThat(SantanderEfectivoLayout.motivoExclusion(cuota().pagado((byte) 1).build()))
                .isEqualTo("La cuota está pagada");
        assertThat(SantanderEfectivoLayout.motivoExclusion(cuota().baja((byte) 1).build()))
                .isEqualTo("La cuota está dada de baja");
        assertThat(SantanderEfectivoLayout.motivoExclusion(cuota().importe1(BigDecimal.ZERO).build()))
                .isEqualTo("Sin importe a publicar");
        assertThat(SantanderEfectivoLayout.motivoExclusion(cuota().importe1(null).build()))
                .isEqualTo("Sin importe a publicar");
        assertThat(SantanderEfectivoLayout.motivoExclusion(cuota().vencimiento1(null).build()))
                .isEqualTo("Sin primer vencimiento");
    }

    @Test
    void nombraElArchivoConLaFechaDeGeneracion() {
        assertThat(SantanderEfectivoLayout.filename(HOY)).isEqualTo("SantanderEfectivo_20260301.xlsx");
    }

}