package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.service.ArancelPorcentajeService;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.domain.model.ArancelPorcentaje;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.emision.application.service.CuotaReferenciaService;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PoliticaArancelariaCalculoServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 7);

    private final ArancelPorcentajeService arancelPorcentajeService = mock(ArancelPorcentajeService.class);
    private final CuotaReferenciaService cuotaReferenciaService = mock(CuotaReferenciaService.class);
    private final PoliticaArancelariaCalculoService service =
            new PoliticaArancelariaCalculoService(arancelPorcentajeService, cuotaReferenciaService);

    private final PoliticaArancelariaContexto contexto =
            new PoliticaArancelariaContexto(HOY, 37, false, 10, true, true, null, null);

    @BeforeEach
    void limpiarCache() {
        service.limpiarCache();
    }

    private ChequeraSerie serie() {
        return ChequeraSerie.builder()
                .facultadId(3)
                .tipoChequeraId(2)
                .chequeraSerieId(18253L)
                .personaId(new BigDecimal("41702121"))
                .documentoId(1)
                .lectivoId(37)
                .arancelTipoId(46)
                .alternativaId(1)
                .becaPorcentaje(BigDecimal.ZERO)
                .build();
    }

    private ChequeraCuota.ChequeraCuotaBuilder cuota(int productoId, String importe1, String importe2,
                                                      String importe3, String original3) {
        return ChequeraCuota.builder()
                .chequeraCuotaId(1L)
                .facultadId(3)
                .tipoChequeraId(2)
                .chequeraSerieId(18253L)
                .productoId(productoId)
                .alternativaId(1)
                .cuotaId(1)
                .arancelTipoId(46)
                .vencimiento1(OffsetDateTime.parse("2026-10-10T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-10-20T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2026-11-05T00:00:00Z"))
                .importe1(new BigDecimal(importe1))
                .importe1Original(new BigDecimal(importe1))
                .importe2(new BigDecimal(importe2))
                .importe2Original(new BigDecimal(importe2))
                .importe3(new BigDecimal(importe3))
                .importe3Original(new BigDecimal(original3))
                .pagado((byte) 0)
                .baja((byte) 0)
                .compensada((byte) 0);
    }

    private ReferenciaCuota referencia(String valor, String regla) {
        return new ReferenciaCuota(2L, "3.2.18253.3.1.10", regla, "MISMA_SERIE",
                new BigDecimal(valor));
    }

    private void porcentajeCien() {
        when(arancelPorcentajeService.findByUnique(anyInt(), anyInt()))
                .thenReturn(ArancelPorcentaje.builder().porcentaje(new BigDecimal("100")).build());
    }

    private void usarReferencia(ReferenciaCuota referencia) {
        when(cuotaReferenciaService.resolver(any(), any(), any())).thenReturn(referencia);
    }

    @Test
    void usaLaCuotaActualDelMismoProductoComoReferencia() {
        porcentajeCien();
        ChequeraCuota seleccionada = cuota(3, "100", "110", "120", "130").build();
        usarReferencia(referencia("150", "MISMO_PRODUCTO"));

        var resultado = service.calcular(seleccionada, serie(), contexto);

        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("150.00");
        assertThat(resultado.valorReferencia()).isEqualByComparingTo("150.00");
        assertThat(resultado.regla()).isEqualTo("MISMO_PRODUCTO");
        assertThat(resultado.vencimiento3Propuesto()).isEqualTo(
                OffsetDateTime.parse("2026-12-17T00:00:00Z"));
    }

    @Test
    void conservaElTercerImporteSiEsMayorQueLaReferencia() {
        porcentajeCien();
        ChequeraCuota seleccionada = cuota(3, "100", "110", "200", "0").build();
        usarReferencia(referencia("150", "MISMO_PRODUCTO"));

        var resultado = service.calcular(seleccionada, serie(), contexto);

        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("200.00");
    }

    @Test
    void aplicaBecaYArancelAlSaneamientoYALaReferencia() {
        when(arancelPorcentajeService.findByUnique(anyInt(), anyInt()))
                .thenReturn(ArancelPorcentaje.builder().porcentaje(new BigDecimal("50")).build());
        ChequeraSerie serie = serie();
        serie.setBecaPorcentaje(new BigDecimal("0.5"));
        ChequeraCuota seleccionada = cuota(3, "50", "75", "100", "200").build();
        usarReferencia(referencia("75", "MISMO_PRODUCTO"));

        var resultado = service.calcular(seleccionada, serie, contexto);

        // 200 * (1 - 0.5) * 50 / 100 = 50; referencia 75
        assertThat(resultado.importe3Saneado()).isEqualByComparingTo("50.00");
        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("75.00");
    }

    @Test
    void conservaElImporteRegistradoSiElSaneadoQuedaDebajoDelSegundo() {
        porcentajeCien();
        ChequeraCuota seleccionada = cuota(3, "378420", "378420", "378420", "369600").build();
        usarReferencia(referencia("368000", "MISMO_PRODUCTO"));

        var resultado = service.calcular(seleccionada, serie(), contexto);

        assertThat(resultado.importe3Saneado()).isEqualByComparingTo("369600.00");
        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("378420.00");
        assertThat(resultado.regla()).isEqualTo("IMPORTE_REGISTRADO");
        assertThat(resultado.vencimiento3Propuesto()).isEqualTo(
                OffsetDateTime.parse("2026-12-17T00:00:00Z"));
    }

    @Test
    void matriculaSinCuotaActualUsaElArancelAlCincuentaPorCiento() {
        porcentajeCien();
        ChequeraCuota seleccionada = cuota(2, "160000", "168000", "176000", "160000").build();
        usarReferencia(referencia("176000", "ARANCEL_50"));

        var resultado = service.calcular(seleccionada, serie(), contexto);

        assertThat(resultado.valorReferencia()).isEqualByComparingTo("176000.00");
        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("176000.00");
        assertThat(resultado.regla()).isEqualTo("ARANCEL_50");
    }

    @Test
    void sinReferenciaDejaElTercerImporteSaneado() {
        porcentajeCien();
        ChequeraCuota seleccionada = cuota(3, "100", "110", "120", "130").build();
        usarReferencia(ReferenciaCuota.sinReferencia());

        var resultado = service.calcular(seleccionada, serie(), contexto);

        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("130.00");
        assertThat(resultado.regla()).isEqualTo("SIN_REFERENCIA");
    }

    @Test
    void puedeDesactivarLaReferencia() {
        porcentajeCien();
        PoliticaArancelariaContexto sinReferencia =
                new PoliticaArancelariaContexto(HOY, 37, false, 10, false, true, null, null);
        ChequeraCuota seleccionada = cuota(3, "100", "110", "120", "130").build();

        var resultado = service.calcular(seleccionada, serie(), sinReferencia);

        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("130.00");
        assertThat(resultado.regla()).isEqualTo("SIN_REFERENCIA");
        verify(cuotaReferenciaService, never()).resolver(any(), any(), any());
    }
}
