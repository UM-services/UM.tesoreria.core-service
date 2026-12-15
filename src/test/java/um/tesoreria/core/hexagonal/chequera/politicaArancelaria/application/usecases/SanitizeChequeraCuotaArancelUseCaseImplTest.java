package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.exception.ArancelPorcentajeException;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.service.ArancelPorcentajeService;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.domain.model.ArancelPorcentaje;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.application.exception.LectivoCuotaException;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.application.service.LectivoCuotaService;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.model.LectivoCuota;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SanitizeChequeraCuotaArancelUseCaseImplTest {

    private static final Integer FACULTAD_ID = 2;
    private static final Integer TIPO_CHEQUERA_ID = 517;
    private static final Long CHEQUERA_SERIE_ID = 2788L;
    private static final Integer PRODUCTO_ID = 3;
    private static final Integer ALTERNATIVA_ID = 1;
    private static final Integer CUOTA_ID = 1;
    private static final Integer ARANCEL_TIPO_ID = 46;
    private static final Integer LECTIVO_ID = 37;

    private final ArancelPorcentajeService arancelPorcentajeService = mock(ArancelPorcentajeService.class);
    private final LectivoCuotaService lectivoCuotaService = mock(LectivoCuotaService.class);
    private final UpdateBarrasUseCase updateBarrasUseCase = mock(UpdateBarrasUseCase.class);

    private final SanitizeChequeraCuotaArancelUseCaseImpl useCase = new SanitizeChequeraCuotaArancelUseCaseImpl(
            arancelPorcentajeService, lectivoCuotaService, updateBarrasUseCase);

    private ChequeraCuota.ChequeraCuotaBuilder cuotaCompleta() {
        return ChequeraCuota.builder()
                .chequeraCuotaId(3167274L)
                .facultadId(FACULTAD_ID)
                .tipoChequeraId(TIPO_CHEQUERA_ID)
                .chequeraSerieId(CHEQUERA_SERIE_ID)
                .productoId(PRODUCTO_ID)
                .alternativaId(ALTERNATIVA_ID)
                .cuotaId(CUOTA_ID)
                .mes(1)
                .anho(2026)
                .arancelTipoId(ARANCEL_TIPO_ID)
                .importe1(new BigDecimal("325000.0000"))
                .importe1Original(new BigDecimal("325000.0000"))
                .importe2(new BigDecimal("341250.0000"))
                .importe2Original(new BigDecimal("341250.0000"))
                .importe3(new BigDecimal("357500.0000"))
                .importe3Original(new BigDecimal("357500.0000"))
                .pagado((byte) 0).baja((byte) 0).manual((byte) 0).compensada((byte) 0);
    }

    private void porcentaje(Integer arancelTipoId, Integer productoId, String porcentaje) {
        when(arancelPorcentajeService.findByUnique(arancelTipoId, productoId))
                .thenReturn(ArancelPorcentaje.builder().porcentaje(new BigDecimal(porcentaje)).build());
    }

    private void diseno(String importe1, String importe2, String importe3) {
        when(lectivoCuotaService.findByUniqueKey(FACULTAD_ID, LECTIVO_ID, TIPO_CHEQUERA_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID))
                .thenReturn(LectivoCuota.builder()
                        .importe1(new BigDecimal(importe1))
                        .importe2(new BigDecimal(importe2))
                        .importe3(new BigDecimal(importe3))
                        .build());
    }

    @Test
    void saneaImportesCompletosAplicandoElPorcentajeYReportaCorreccion() {
        porcentaje(ARANCEL_TIPO_ID, PRODUCTO_ID, "50.00");
        diseno("325000.0000", "341250.0000", "357500.0000");
        var cuota = cuotaCompleta().build();

        var corregida = useCase.sanitize(cuota, ARANCEL_TIPO_ID, LECTIVO_ID, BigDecimal.ZERO);

        assertThat(corregida).isTrue();
        assertThat(cuota.getImporte1()).isEqualByComparingTo("162500.0000");
        assertThat(cuota.getImporte2()).isEqualByComparingTo("170625.0000");
        assertThat(cuota.getImporte3()).isEqualByComparingTo("178750.0000");
        assertThat(cuota.getImporte1Original()).isEqualByComparingTo("325000.0000");
    }

    @Test
    void noReportaCorreccionSiYaEstaParcial() {
        porcentaje(ARANCEL_TIPO_ID, PRODUCTO_ID, "50.00");
        diseno("325000.0000", "341250.0000", "357500.0000");
        var cuota = cuotaCompleta()
                .importe1(new BigDecimal("162500.0000"))
                .importe2(new BigDecimal("170625.0000"))
                .importe3(new BigDecimal("178750.0000"))
                .build();

        var corregida = useCase.sanitize(cuota, ARANCEL_TIPO_ID, LECTIVO_ID, BigDecimal.ZERO);

        assertThat(corregida).isFalse();
        assertThat(cuota.getImporte1()).isEqualByComparingTo("162500.0000");
    }

    @Test
    void sinFilaDePorcentajeAsumeCienYNoCorrige() {
        when(arancelPorcentajeService.findByUnique(ARANCEL_TIPO_ID, PRODUCTO_ID))
                .thenThrow(new ArancelPorcentajeException(ARANCEL_TIPO_ID, PRODUCTO_ID));
        diseno("325000.0000", "341250.0000", "357500.0000");
        var cuota = cuotaCompleta().build();

        var corregida = useCase.sanitize(cuota, ARANCEL_TIPO_ID, LECTIVO_ID, BigDecimal.ZERO);

        assertThat(corregida).isFalse();
        assertThat(cuota.getImporte1()).isEqualByComparingTo("325000.0000");
    }

    @Test
    void usaElArancelTipoDeLaSerieSiLaCuotaNoLoTiene() {
        porcentaje(99, PRODUCTO_ID, "50.00");
        diseno("325000.0000", "341250.0000", "357500.0000");
        var cuota = cuotaCompleta().arancelTipoId(null).build();

        var corregida = useCase.sanitize(cuota, 99, LECTIVO_ID, BigDecimal.ZERO);

        assertThat(corregida).isTrue();
        assertThat(cuota.getImporte1()).isEqualByComparingTo("162500.0000");
    }

    @Test
    void saneaAunqueNoExistaElDiseno() {
        porcentaje(ARANCEL_TIPO_ID, PRODUCTO_ID, "50.00");
        when(lectivoCuotaService.findByUniqueKey(FACULTAD_ID, LECTIVO_ID, TIPO_CHEQUERA_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID))
                .thenThrow(new LectivoCuotaException(FACULTAD_ID, LECTIVO_ID, TIPO_CHEQUERA_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID));
        var cuota = cuotaCompleta().build();

        var corregida = useCase.sanitize(cuota, ARANCEL_TIPO_ID, LECTIVO_ID, BigDecimal.ZERO);

        assertThat(corregida).isTrue();
        assertThat(cuota.getImporte1()).isEqualByComparingTo("162500.0000");
    }

    @Test
    void noRecalculaCodigoDeBarrasSiLaCuotaSinteticaNoTieneIdentidadCompleta() {
        porcentaje(ARANCEL_TIPO_ID, PRODUCTO_ID, "50.00");
        diseno("325000.0000", "341250.0000", "357500.0000");
        var cuota = cuotaCompleta()
                .chequeraSerieId(null)
                .mes(null)
                .anho(null)
                .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2027-01-31T00:00:00Z"))
                .build();

        var corregida = useCase.sanitize(cuota, ARANCEL_TIPO_ID, LECTIVO_ID, BigDecimal.ZERO);

        assertThat(corregida).isTrue();
        assertThat(cuota.getCodigoBarras()).isNull();
        verify(updateBarrasUseCase, org.mockito.Mockito.never()).calculateCodigoBarras(cuota);
    }

    @Test
    void recalculaElCodigoDeBarrasDespuesDeSanear() {
        porcentaje(ARANCEL_TIPO_ID, PRODUCTO_ID, "50.00");
        diseno("325000.0000", "341250.0000", "357500.0000");
        String codigoBarras = "2550235902550312261003172501012202609517021095170315";
        var cuota = cuotaCompleta()
                .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2027-01-31T00:00:00Z"))
                .codigoBarras("codigo-viejo")
                .build();
        when(updateBarrasUseCase.calculateCodigoBarras(cuota)).thenReturn(codigoBarras);

        var corregida = useCase.sanitize(cuota, ARANCEL_TIPO_ID, LECTIVO_ID, BigDecimal.ZERO);

        assertThat(corregida).isTrue();
        assertThat(cuota.getCodigoBarras()).isEqualTo(codigoBarras);
        verify(updateBarrasUseCase).calculateCodigoBarras(cuota);
    }

    @Test
    void respetaLaBecaRegistradaYNoCorrigeUnaCuotaYaSaneada() {
        porcentaje(ARANCEL_TIPO_ID, PRODUCTO_ID, "100.00");
        diseno("385000.0000", "404250.0000", "423500.0000");
        var cuota = cuotaCompleta()
                .importe1(new BigDecimal("192500.0000"))
                .importe2(new BigDecimal("202125.0000"))
                .importe3(new BigDecimal("211750.0000"))
                .importe1Original(new BigDecimal("385000.0000"))
                .importe2Original(new BigDecimal("404250.0000"))
                .importe3Original(new BigDecimal("423500.0000"))
                .build();

        var corregida = useCase.sanitize(cuota, ARANCEL_TIPO_ID, LECTIVO_ID, new BigDecimal("0.50"));

        assertThat(corregida).isFalse();
        assertThat(cuota.getImporte1()).isEqualByComparingTo("192500.0000");
        assertThat(cuota.getImporte2()).isEqualByComparingTo("202125.0000");
        assertThat(cuota.getImporte3()).isEqualByComparingTo("211750.0000");
    }

    @Test
    void corrigeUnaCuotaSinBecaAplicandoLaBecaYElArancel() {
        porcentaje(ARANCEL_TIPO_ID, PRODUCTO_ID, "100.00");
        diseno("385000.0000", "404250.0000", "423500.0000");
        var cuota = cuotaCompleta()
                .importe1(new BigDecimal("385000.0000"))
                .importe2(new BigDecimal("404250.0000"))
                .importe3(new BigDecimal("423500.0000"))
                .importe1Original(new BigDecimal("385000.0000"))
                .importe2Original(new BigDecimal("404250.0000"))
                .importe3Original(new BigDecimal("423500.0000"))
                .build();

        var corregida = useCase.sanitize(cuota, ARANCEL_TIPO_ID, LECTIVO_ID, new BigDecimal("0.50"));

        assertThat(corregida).isTrue();
        assertThat(cuota.getImporte1()).isEqualByComparingTo("192500.0000");
        assertThat(cuota.getImporte2()).isEqualByComparingTo("202125.0000");
        assertThat(cuota.getImporte3()).isEqualByComparingTo("211750.0000");
    }

    @Test
    void componeLaBecaConUnArancelParcial() {
        porcentaje(ARANCEL_TIPO_ID, PRODUCTO_ID, "50.00");
        diseno("325000.0000", "341250.0000", "357500.0000");
        var cuota = cuotaCompleta().build();

        var corregida = useCase.sanitize(cuota, ARANCEL_TIPO_ID, LECTIVO_ID, new BigDecimal("0.50"));

        assertThat(corregida).isTrue();
        assertThat(cuota.getImporte1()).isEqualByComparingTo("81250.0000");
        assertThat(cuota.getImporte2()).isEqualByComparingTo("85312.5000");
        assertThat(cuota.getImporte3()).isEqualByComparingTo("89375.0000");
    }

    @Test
    void noAplicaBecaAlProductoMatricula() {
        porcentaje(ARANCEL_TIPO_ID, 2, "100.00");
        var cuota = cuotaCompleta()
                .productoId(2)
                .importe1(new BigDecimal("192500.0000"))
                .importe2(new BigDecimal("202125.0000"))
                .importe3(new BigDecimal("211750.0000"))
                .importe1Original(new BigDecimal("192500.0000"))
                .importe2Original(new BigDecimal("202125.0000"))
                .importe3Original(new BigDecimal("211750.0000"))
                .build();

        var corregida = useCase.sanitize(cuota, ARANCEL_TIPO_ID, LECTIVO_ID, new BigDecimal("0.50"));

        assertThat(corregida).isFalse();
        assertThat(cuota.getImporte1()).isEqualByComparingTo("192500.0000");
    }

    @Test
    void noRompeSiLaCuotaEsNula() {
        assertThat(useCase.sanitize(null, ARANCEL_TIPO_ID, LECTIVO_ID, new BigDecimal("0.50"))).isFalse();
    }

}
