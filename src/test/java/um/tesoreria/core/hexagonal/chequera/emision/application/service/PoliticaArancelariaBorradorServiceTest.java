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

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PoliticaArancelariaBorradorServiceTest {

    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final BigDecimal CINCUENTA = new BigDecimal("50");

    @Mock
    private ArancelPorcentajeService arancelPorcentajeService;

    @InjectMocks
    private PoliticaArancelariaBorradorService service;

    @Test
    void saneaLaCuotaDesdeElDisenoSinReferencia() {
        BorradorCuota cuota = cuota(2, 1,
                "160500", "168525", "176550",
                "160500", "168525", "175615", false);
        when(arancelPorcentajeService.findByUnique(46, 2)).thenReturn(porcentaje(CIEN));

        var resultado = service.calcular(borrador(new BigDecimal("0"), cuota), cuota);

        assertEquals(0, cuota.getImporte3Borrador().compareTo(new BigDecimal("176550.00")));
        assertEquals(0, cuota.getImporte1Borrador().compareTo(new BigDecimal("160500.00")));
        assertEquals(0, cuota.getImporte2Borrador().compareTo(new BigDecimal("168525.00")));
        assertEquals((byte) 1, cuota.getModificado());
        assertNull(resultado.referencia());
        assertEquals("SIN_REFERENCIA", resultado.regla());
    }

    @Test
    void usaArancelAlCienPorCientoParaMatricula() {
        BorradorCuota matricula = cuota(2, 1,
                "160500", "168525", "176550",
                "160500", "168525", "175615", false);
        BorradorCuota arancel = cuota(3, 10,
                "352000", "362560", "373120",
                "176000", "181280", "186560", false);
        arancel.setVencimiento1(OffsetDateTime.now().plusDays(5));
        arancel.setVencimiento2(OffsetDateTime.now().plusDays(15));
        when(arancelPorcentajeService.findByUnique(46, 2)).thenReturn(porcentaje(CIEN));
        when(arancelPorcentajeService.findByUnique(46, 3)).thenReturn(porcentaje(CINCUENTA));

        var resultado = service.calcular(borrador(new BigDecimal("0"), matricula, arancel), matricula);

        assertEquals(0, matricula.getImporte3Borrador().compareTo(new BigDecimal("176550.00")));
        assertEquals(0, resultado.valorReferencia().compareTo(new BigDecimal("176000.00")));
        assertEquals("ARANCEL_50", resultado.regla());
        assertEquals(arancel, resultado.referencia());
    }

    @Test
    void prefiereLaReferenciaDelMismoProducto() {
        BorradorCuota primera = cuota(2, 1,
                "160500", "168525", "176550",
                "160500", "168525", "176550", false);
        BorradorCuota segunda = cuota(2, 2,
                "170500", "175615", "180730",
                "170500", "175615", "180730", false);
        segunda.setVencimiento1(OffsetDateTime.now().plusDays(5));
        segunda.setVencimiento2(OffsetDateTime.now().plusDays(15));
        when(arancelPorcentajeService.findByUnique(46, 2)).thenReturn(porcentaje(CIEN));

        var resultado = service.calcular(borrador(new BigDecimal("0"), primera, segunda), primera);

        assertEquals("MISMO_PRODUCTO", resultado.regla());
        assertEquals(0, resultado.valorReferencia().compareTo(new BigDecimal("170500.00")));
        assertEquals(segunda, resultado.referencia());
    }

    @Test
    void saneaLaReferenciaSiNoEsManualNiProtegida() {
        BorradorCuota matricula = cuota(2, 1,
                "160500", "168525", "176550",
                "160500", "168525", "176550", false);
        BorradorCuota arancel = cuota(3, 10,
                "352000", "362560", "373120",
                "100", "100", "100", false);
        arancel.setVencimiento1(OffsetDateTime.now().plusDays(5));
        arancel.setVencimiento2(OffsetDateTime.now().plusDays(15));
        when(arancelPorcentajeService.findByUnique(46, 2)).thenReturn(porcentaje(CIEN));
        when(arancelPorcentajeService.findByUnique(46, 3)).thenReturn(porcentaje(CINCUENTA));

        service.calcular(borrador(new BigDecimal("0"), matricula, arancel), matricula);

        assertEquals(0, arancel.getImporte1Borrador().compareTo(new BigDecimal("176000.00")));
        assertEquals(0, arancel.getImporte2Borrador().compareTo(new BigDecimal("181280.00")));
        assertEquals(0, arancel.getImporte3Borrador().compareTo(new BigDecimal("186560.00")));
        assertEquals((byte) 1, arancel.getModificado());
    }

    @Test
    void noActualizaUnaReferenciaManualPeroUsaSuValorSaneado() {
        BorradorCuota matricula = cuota(2, 1,
                "160500", "168525", "176550",
                "160500", "168525", "176550", false);
        BorradorCuota arancel = cuota(3, 10,
                "352000", "362560", "373120",
                "100", "100", "100", true);
        arancel.setVencimiento1(OffsetDateTime.now().plusDays(5));
        arancel.setVencimiento2(OffsetDateTime.now().plusDays(15));
        when(arancelPorcentajeService.findByUnique(46, 2)).thenReturn(porcentaje(CIEN));

        var resultado = service.calcular(borrador(new BigDecimal("0"), matricula, arancel), matricula);

        assertEquals(0, arancel.getImporte1Borrador().compareTo(new BigDecimal("100.00")));
        assertEquals(0, resultado.valorReferencia().compareTo(new BigDecimal("176000.00")));
        assertEquals("ARANCEL_50", resultado.regla());
    }

    @Test
    void productoConBecaYArancelParcialAplicaLaFormulaDeEmision() {
        BorradorCuota cuota = cuota(3, 6,
                "292000", "306600", "321200",
                "146000", "153300", "160600", false);
        when(arancelPorcentajeService.findByUnique(46, 3)).thenReturn(porcentaje(CINCUENTA));

        var resultado = service.calcular(borrador(new BigDecimal("0.5"), cuota), cuota);

        assertEquals(0, cuota.getImporte1Borrador().compareTo(new BigDecimal("73000.00")));
        assertEquals(0, cuota.getImporte2Borrador().compareTo(new BigDecimal("76650.00")));
        assertEquals(0, cuota.getImporte3Borrador().compareTo(new BigDecimal("80300.00")));
        assertEquals(0, resultado.importe3().compareTo(new BigDecimal("80300.00")));
    }

    @Test
    void sinReferenciaUsaElImporteSaneado() {
        BorradorCuota cuota = cuota(2, 1,
                "160500", "168525", "176550",
                "160500", "168525", "175615", false);
        when(arancelPorcentajeService.findByUnique(46, 2)).thenReturn(porcentaje(CIEN));

        var resultado = service.calcular(borrador(new BigDecimal("0"), cuota), cuota);

        assertNull(resultado.referencia());
        assertNotNull(resultado.importe3());
        assertEquals(0, resultado.importe3().compareTo(new BigDecimal("176550.00")));
        assertTrue(resultado.valorReferencia().signum() == 0);
    }

    private BorradorChequera borrador(BigDecimal beca, BorradorCuota... cuotas) {
        return BorradorChequera.builder()
                .borradorId(1L)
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
