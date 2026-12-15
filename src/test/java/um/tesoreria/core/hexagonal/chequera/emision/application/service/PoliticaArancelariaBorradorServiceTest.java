package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.service.ArancelPorcentajeService;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.domain.model.ArancelPorcentaje;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuota;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PoliticaArancelariaBorradorServiceTest {

    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final BigDecimal CINCUENTA = new BigDecimal("50");

    @Mock
    private ArancelPorcentajeService arancelPorcentajeService;

    @Mock
    private CuotaReferenciaService cuotaReferenciaService;

    @InjectMocks
    private PoliticaArancelariaBorradorService service;

    @Test
    void saneaLaCuotaDesdeElDisenoSinReferencia() {
        BorradorCuota cuota = cuota(2, 1,
                "160500", "168525", "176550",
                "160500", "168525", "175615", false);
        when(arancelPorcentajeService.findByUnique(46, 2)).thenReturn(porcentaje(CIEN));
        when(cuotaReferenciaService.resolver(any(), any(), any(), any()))
                .thenReturn(ReferenciaCuota.sinReferencia());

        var resultado = service.calcular(borrador(new BigDecimal("0"), cuota), cuota);

        assertEquals(0, cuota.getImporte3Borrador().compareTo(new BigDecimal("176550.00")));
        assertEquals(0, cuota.getImporte1Borrador().compareTo(new BigDecimal("160500.00")));
        assertEquals(0, cuota.getImporte2Borrador().compareTo(new BigDecimal("168525.00")));
        assertEquals((byte) 1, cuota.getModificado());
        assertFalse(resultado.referencia().presente());
        assertEquals("SIN_REFERENCIA", resultado.regla());
        assertTrue(resultado.valorReferencia().signum() == 0);
    }

    @Test
    void usaArancelAlCienPorCientoParaMatricula() {
        BorradorCuota matricula = cuota(2, 1,
                "160500", "168525", "176550",
                "160500", "168525", "175615", false);
        when(arancelPorcentajeService.findByUnique(46, 2)).thenReturn(porcentaje(CIEN));
        when(cuotaReferenciaService.resolver(any(), any(), any(), any())).thenReturn(
                new ReferenciaCuota(10L, "3.37.2.3.1.10", "ARANCEL_50", "DISENO",
                        new BigDecimal("176000")));

        var resultado = service.calcular(borrador(new BigDecimal("0"), matricula), matricula);

        assertEquals(0, matricula.getImporte3Borrador().compareTo(new BigDecimal("176550.00")));
        assertEquals(0, resultado.valorReferencia().compareTo(new BigDecimal("176000.00")));
        assertEquals("ARANCEL_50", resultado.regla());
        assertTrue(resultado.referencia().presente());
    }

    @Test
    void laReferenciaPuedeSuperarElImporteSaneado() {
        BorradorCuota cuota = cuota(3, 7,
                "298000", "312900", "327800",
                "149000", "156450", "163900", false);
        when(arancelPorcentajeService.findByUnique(46, 3)).thenReturn(porcentaje(CINCUENTA));
        when(cuotaReferenciaService.resolver(any(), any(), any(), any())).thenReturn(
                new ReferenciaCuota(null, "diseno:3.37.2.3.1.10", "ARANCEL_50", "DISENO",
                        new BigDecimal("211500")));

        var resultado = service.calcular(borrador(new BigDecimal("0"), cuota), cuota);

        assertEquals(0, cuota.getImporte3Borrador().compareTo(new BigDecimal("211500.00")));
        assertEquals(0, resultado.importe3().compareTo(new BigDecimal("211500.00")));
        assertEquals("ARANCEL_50", resultado.regla());
    }

    @Test
    void productoConBecaYArancelParcialAplicaLaFormulaDeEmision() {
        BorradorCuota cuota = cuota(3, 6,
                "292000", "306600", "321200",
                "146000", "153300", "160600", false);
        when(arancelPorcentajeService.findByUnique(46, 3)).thenReturn(porcentaje(CINCUENTA));
        when(cuotaReferenciaService.resolver(any(), any(), any(), any()))
                .thenReturn(ReferenciaCuota.sinReferencia());

        var resultado = service.calcular(borrador(new BigDecimal("0.5"), cuota), cuota);

        assertEquals(0, cuota.getImporte1Borrador().compareTo(new BigDecimal("73000.00")));
        assertEquals(0, cuota.getImporte2Borrador().compareTo(new BigDecimal("76650.00")));
        assertEquals(0, cuota.getImporte3Borrador().compareTo(new BigDecimal("80300.00")));
        assertEquals(0, resultado.importe3().compareTo(new BigDecimal("80300.00")));
    }

    @Test
    void laReferenciaRealNoSeModifica() {
        BorradorCuota cuota = cuota(3, 7,
                "298000", "312900", "327800",
                "149000", "156450", "163900", false);
        when(arancelPorcentajeService.findByUnique(46, 3)).thenReturn(porcentaje(CINCUENTA));
        ReferenciaCuota referencia = new ReferenciaCuota(99L, "2.2.30871.3.1.10",
                "MISMO_PRODUCTO", "MISMA_SERIE", new BigDecimal("211500"));
        when(cuotaReferenciaService.resolver(any(), any(), any(), any())).thenReturn(referencia);

        service.calcular(borrador(new BigDecimal("0"), cuota), cuota);

        assertEquals(0, referencia.valor().compareTo(new BigDecimal("211500")));
        assertEquals(99L, referencia.chequeraCuotaId());
        assertEquals("2.2.30871.3.1.10", referencia.key());
        assertEquals(0, cuota.getImporte3Borrador().compareTo(new BigDecimal("211500.00")));
    }

    @Test
    void usaElTipoDeReferenciaElegidoPorElUsuario() {
        BorradorCuota cuota = cuota(3, 7,
                "298000", "312900", "327800",
                "149000", "156450", "163900", false);
        when(arancelPorcentajeService.findByUnique(46, 3)).thenReturn(porcentaje(CINCUENTA));
        when(cuotaReferenciaService.resolver(any(), any(), any(), eq(519))).thenReturn(
                new ReferenciaCuota(null, "diseno:3.37.519.3.1.10", "MISMO_PRODUCTO",
                        "DISENO_MANUAL", new BigDecimal("211500")));

        var resultado = service.calcular(borrador(new BigDecimal("0"), cuota), cuota, 519);

        assertEquals(0, cuota.getImporte3Borrador().compareTo(new BigDecimal("211500.00")));
        assertEquals("DISENO_MANUAL", resultado.referencia().origen());
        assertTrue(resultado.referencia().presente());
    }

    private BorradorChequera borrador(BigDecimal beca, BorradorCuota... cuotas) {
        return BorradorChequera.builder()
                .borradorId(1L)
                .personaId(new BigDecimal("41702121"))
                .documentoId(1)
                .facultadId(3)
                .tipoChequeraId(2)
                .chequeraSerieId(18253L)
                .arancelTipoId(46)
                .becaPorcentaje(beca)
                .cuotas(new ArrayList<>(List.of(cuotas)))
                .build();
    }

    private BorradorCuota cuota(int productoId, int cuotaId,
                                String original1, String original2, String original3,
                                String actual1, String actual2, String actual3,
                                boolean manual) {
        OffsetDateTime ahora = OffsetDateTime.now();
        return BorradorCuota.builder()
                .productoId(productoId)
                .alternativaId(1)
                .cuotaId(cuotaId)
                .mes(6)
                .anio(2026)
                .arancelTipoId(46)
                .vencimiento1(ahora.minusMonths(6))
                .vencimiento2(ahora.minusMonths(5))
                .vencimiento3(ahora.minusDays(10))
                .importe1Original(new BigDecimal(original1))
                .importe2Original(new BigDecimal(original2))
                .importe3Original(new BigDecimal(original3))
                .importe1Borrador(new BigDecimal(actual1))
                .importe2Borrador(new BigDecimal(actual2))
                .importe3Borrador(new BigDecimal(actual3))
                .pagado((byte) 0)
                .baja((byte) 0)
                .compensada((byte) 0)
                .manual(manual ? (byte) 1 : (byte) 0)
                .bloqueado(manual ? (byte) 1 : (byte) 0)
                .modificado((byte) 0)
                .build();
    }

    private ArancelPorcentaje porcentaje(BigDecimal valor) {
        return ArancelPorcentaje.builder().porcentaje(valor).build();
    }
}
