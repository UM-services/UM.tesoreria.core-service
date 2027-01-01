package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaReferencia;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSerie;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCalculoGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PoliticaArancelariaCalculoServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 7);

    private final PoliticaArancelariaCalculoGateway calculoGateway = mock(PoliticaArancelariaCalculoGateway.class);
    private final PoliticaArancelariaCalculoService service = new PoliticaArancelariaCalculoService(calculoGateway);

    private final PoliticaArancelariaContexto contexto =
            new PoliticaArancelariaContexto(HOY, 37, false, 10, true, true, null, null);

    @BeforeEach
    void limpiarCache() {
        service.limpiarCache();
    }

    private PoliticaArancelariaSerie serie() {
        return PoliticaArancelariaSerie.builder()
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

    private PoliticaArancelariaCuota.PoliticaArancelariaCuotaBuilder cuota(int productoId, String importe1,
                                                                           String importe2, String importe3,
                                                                           String original3) {
        return PoliticaArancelariaCuota.builder()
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

    private PoliticaArancelariaReferencia referencia(String valor, String regla) {
        return new PoliticaArancelariaReferencia(2L, "3.2.18253.3.1.10", regla, "MISMA_SERIE",
                new BigDecimal(valor));
    }

    private void porcentajeCien() {
        when(calculoGateway.findPorcentaje(anyInt(), anyInt()))
                .thenReturn(Optional.of(new BigDecimal("100")));
    }

    private void usarReferencia(PoliticaArancelariaReferencia referencia) {
        when(calculoGateway.resolver(any(), any(), any())).thenReturn(referencia);
    }

    @Test
    void usaLaCuotaActualDelMismoProductoComoReferencia() {
        porcentajeCien();
        PoliticaArancelariaCuota seleccionada = cuota(3, "100", "110", "120", "130").build();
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
        PoliticaArancelariaCuota seleccionada = cuota(3, "100", "110", "200", "0").build();
        usarReferencia(referencia("150", "MISMO_PRODUCTO"));

        var resultado = service.calcular(seleccionada, serie(), contexto);

        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("200.00");
    }

    @Test
    void aplicaBecaYArancelAlSaneamientoYALaReferencia() {
        when(calculoGateway.findPorcentaje(anyInt(), anyInt()))
                .thenReturn(Optional.of(new BigDecimal("50")));
        PoliticaArancelariaSerie serie = serie();
        serie.setBecaPorcentaje(new BigDecimal("0.5"));
        PoliticaArancelariaCuota seleccionada = cuota(3, "50", "75", "100", "200").build();
        usarReferencia(referencia("75", "MISMO_PRODUCTO"));

        var resultado = service.calcular(seleccionada, serie, contexto);

        assertThat(resultado.importe3Saneado()).isEqualByComparingTo("50.00");
        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("75.00");
    }

    @Test
    void conservaElImporteRegistradoSiElSaneadoQuedaDebajoDelSegundo() {
        porcentajeCien();
        PoliticaArancelariaCuota seleccionada = cuota(3, "378420", "378420", "378420", "369600").build();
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
        PoliticaArancelariaCuota seleccionada = cuota(2, "160000", "168000", "176000", "160000").build();
        usarReferencia(referencia("176000", "ARANCEL_50"));

        var resultado = service.calcular(seleccionada, serie(), contexto);

        assertThat(resultado.valorReferencia()).isEqualByComparingTo("176000.00");
        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("176000.00");
        assertThat(resultado.regla()).isEqualTo("ARANCEL_50");
    }

    @Test
    void sinReferenciaDejaElTercerImporteSaneado() {
        porcentajeCien();
        PoliticaArancelariaCuota seleccionada = cuota(3, "100", "110", "120", "130").build();
        usarReferencia(PoliticaArancelariaReferencia.sinReferencia());

        var resultado = service.calcular(seleccionada, serie(), contexto);

        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("130.00");
        assertThat(resultado.regla()).isEqualTo("SIN_REFERENCIA");
    }

    @Test
    void puedeDesactivarLaReferencia() {
        porcentajeCien();
        PoliticaArancelariaContexto sinReferencia =
                new PoliticaArancelariaContexto(HOY, 37, false, 10, false, true, null, null);
        PoliticaArancelariaCuota seleccionada = cuota(3, "100", "110", "120", "130").build();

        var resultado = service.calcular(seleccionada, serie(), sinReferencia);

        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("130.00");
        assertThat(resultado.regla()).isEqualTo("SIN_REFERENCIA");
        verify(calculoGateway, never()).resolver(any(), any(), any());
    }

    @Test
    void sinReferenciaConservaElImporteRegistradoSiElSaneadoEsMenor() {
        porcentajeCien();
        PoliticaArancelariaCuota seleccionada = cuota(3, "40000", "44000", "52000", "46000").build();
        usarReferencia(PoliticaArancelariaReferencia.sinReferencia());

        var resultado = service.calcular(seleccionada, serie(), contexto);

        assertThat(resultado.importe3Saneado()).isEqualByComparingTo("46000.00");
        assertThat(resultado.valorReferencia()).isEqualByComparingTo("0");
        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("52000.00");
        assertThat(resultado.regla()).isEqualTo("IMPORTE_CONSERVADO");
        assertThat(resultado.vencimiento3Propuesto()).isEqualTo(
                OffsetDateTime.parse("2026-12-17T00:00:00Z"));
    }

    @Test
    void sinReferenciaMantieneSinReferenciaSiElSaneadoEsIgualAlRegistrado() {
        porcentajeCien();
        PoliticaArancelariaCuota seleccionada = cuota(3, "40000", "44000", "46000", "46000").build();
        usarReferencia(PoliticaArancelariaReferencia.sinReferencia());

        var resultado = service.calcular(seleccionada, serie(), contexto);

        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("46000.00");
        assertThat(resultado.regla()).isEqualTo("SIN_REFERENCIA");
    }

    @Test
    void conReferenciaSiElSugeridoEsMenorQueElRegistradoLoActualiza() {
        porcentajeCien();
        PoliticaArancelariaCuota seleccionada = cuota(3, "40000", "44000", "52000", "46000").build();
        usarReferencia(referencia("46000", "MISMO_PRODUCTO"));

        var resultado = service.calcular(seleccionada, serie(), contexto);

        assertThat(resultado.importe3Propuesto()).isEqualByComparingTo("46000.00");
        assertThat(resultado.regla()).isEqualTo("MISMO_PRODUCTO");
    }
}
