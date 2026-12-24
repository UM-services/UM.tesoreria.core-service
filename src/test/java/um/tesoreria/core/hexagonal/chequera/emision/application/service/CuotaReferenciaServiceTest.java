package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.CuotaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.LectivoCuotaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SeleccionReferencia;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.TipoChequeraEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCatalogoGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCuotaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionSerieGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CuotaReferenciaServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 11);

    private final EmisionCuotaGateway cuotaGateway = mock(EmisionCuotaGateway.class);
    private final EmisionSerieGateway serieGateway = mock(EmisionSerieGateway.class);
    private final EmisionCatalogoGateway catalogoGateway = mock(EmisionCatalogoGateway.class);

    private final CuotaReferenciaService service = new CuotaReferenciaService(
            cuotaGateway, serieGateway, catalogoGateway);

    @BeforeEach
    void limpiarCache() {
        service.invalidar();
    }

    private SeleccionReferencia seleccion(int productoId, int cuotaId) {
        return new SeleccionReferencia(new BigDecimal("41795730"), 1, 2, 2, 1, 30871L,
                productoId, cuotaId, 2, 2, BigDecimal.ZERO);
    }

    private SerieEmision serie() {
        return SerieEmision.builder()
                .facultadId(2)
                .tipoChequeraId(2)
                .chequeraSerieId(30871L)
                .personaId(new BigDecimal("41795730"))
                .documentoId(1)
                .lectivoId(36)
                .arancelTipoId(2)
                .alternativaId(1)
                .becaPorcentaje(BigDecimal.ZERO)
                .build();
    }

    private CuotaEmision cuota(int productoId, int cuotaId, String vencimiento1,
                               String vencimiento2, String importe1Original) {
        return CuotaEmision.builder()
                .chequeraCuotaId(10L + cuotaId)
                .facultadId(2)
                .tipoChequeraId(2)
                .chequeraSerieId(30871L)
                .productoId(productoId)
                .alternativaId(1)
                .cuotaId(cuotaId)
                .arancelTipoId(2)
                .vencimiento1(OffsetDateTime.parse(vencimiento1))
                .vencimiento2(OffsetDateTime.parse(vencimiento2))
                .importe1(new BigDecimal(importe1Original))
                .importe1Original(new BigDecimal(importe1Original))
                .build();
    }

    private void porcentajeArancelCincuenta() {
        when(catalogoGateway.porcentajeArancel(anyInt(), anyInt())).thenReturn(new BigDecimal("50"));
    }

    @Test
    void usaLaCuotaRealDeLaMismaSerie() {
        porcentajeArancelCincuenta();
        when(serieGateway.serieByUnique(2, 2, 30871L)).thenReturn(serie());
        when(cuotaGateway.cuotasBySerieAlternativa(2, 2, 30871L, 1)).thenReturn(List.of(
                cuota(3, 8, "2026-12-10T00:00:00Z", "2026-12-31T00:00:00Z", "352000")));
        when(catalogoGateway.diseno(2, 37, 2)).thenReturn(List.of());

        ReferenciaCuota referencia = service.resolver(seleccion(3, 7), HOY, 37);

        assertThat(referencia.regla()).isEqualTo("MISMO_PRODUCTO");
        assertThat(referencia.origen()).isEqualTo("MISMA_SERIE");
        assertThat(referencia.key()).isEqualTo("2.2.30871.3.1.8");
        assertThat(referencia.valor()).isEqualByComparingTo("176000");
    }

    @Test
    void usaElDisenoCuandoNoHayCuotaRealEnLaMismaSerie() {
        porcentajeArancelCincuenta();
        when(serieGateway.serieByUnique(2, 2, 30871L)).thenReturn(serie());
        when(cuotaGateway.cuotasBySerieAlternativa(2, 2, 30871L, 1)).thenReturn(List.of());
        when(catalogoGateway.diseno(2, 37, 2)).thenReturn(List.of(
                LectivoCuotaEmision.builder()
                        .facultadId(2).lectivoId(37).tipoChequeraId(2).productoId(3)
                        .alternativaId(1).cuotaId(10)
                        .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                        .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                        .importe1(new BigDecimal("423000"))
                        .build()));

        ReferenciaCuota referencia = service.resolver(seleccion(3, 7), HOY, 37);

        assertThat(referencia.regla()).isEqualTo("MISMO_PRODUCTO");
        assertThat(referencia.origen()).isEqualTo("DISENO");
        assertThat(referencia.key()).startsWith("diseno:2.37.2.3.1.10");
        assertThat(referencia.valor()).isEqualByComparingTo("211500");
    }

    @Test
    void cacheaLaCargaPorSeleccionEInvalida() {
        porcentajeArancelCincuenta();
        when(serieGateway.serieByUnique(2, 2, 30871L)).thenReturn(serie());
        when(cuotaGateway.cuotasBySerieAlternativa(2, 2, 30871L, 1)).thenReturn(List.of());
        when(catalogoGateway.diseno(2, 37, 2)).thenReturn(List.of(
                LectivoCuotaEmision.builder()
                        .facultadId(2).lectivoId(37).tipoChequeraId(2).productoId(3)
                        .alternativaId(1).cuotaId(10)
                        .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                        .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                        .importe1(new BigDecimal("423000"))
                        .build()));

        service.resolver(seleccion(3, 7), HOY, 37);
        service.resolver(seleccion(3, 7), HOY, 37);

        verify(serieGateway, times(1)).serieByUnique(2, 2, 30871L);
        verify(catalogoGateway, times(1)).porcentajeArancel(anyInt(), anyInt());

        service.invalidar();
        service.resolver(seleccion(3, 7), HOY, 37);
        verify(serieGateway, times(2)).serieByUnique(2, 2, 30871L);
        verify(catalogoGateway, times(2)).porcentajeArancel(anyInt(), anyInt());
    }

    @Test
    void usaElDisenoDelTipoManual() {
        porcentajeArancelCincuenta();
        when(serieGateway.serieByUnique(2, 2, 30871L)).thenReturn(serie());
        when(cuotaGateway.cuotasBySerieAlternativa(2, 2, 30871L, 1)).thenReturn(List.of());
        when(catalogoGateway.diseno(2, 37, 519)).thenReturn(List.of(
                LectivoCuotaEmision.builder()
                        .facultadId(2).lectivoId(37).tipoChequeraId(519).productoId(3)
                        .alternativaId(1).cuotaId(10)
                        .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                        .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                        .importe1(new BigDecimal("423000"))
                        .build()));

        ReferenciaCuota referencia = service.resolver(seleccion(3, 7), HOY, 37, 519);

        assertThat(referencia.regla()).isEqualTo("MISMO_PRODUCTO");
        assertThat(referencia.origen()).isEqualTo("DISENO_MANUAL");
        assertThat(referencia.key()).startsWith("diseno:2.37.519.3.1.10");
        assertThat(referencia.valor()).isEqualByComparingTo("211500");
    }

    @Test
    void devuelveCandidatosDeLaMismaFacultadYSede() {
        porcentajeArancelCincuenta();
        when(catalogoGateway.tiposReferencia(2, 37, 1))
                .thenReturn(List.of(tipo(519, "Tipo 519"), tipo(520, "Tipo 520")));
        when(catalogoGateway.diseno(2, 37, 519)).thenReturn(List.of(
                LectivoCuotaEmision.builder()
                        .facultadId(2).lectivoId(37).tipoChequeraId(519).productoId(3)
                        .alternativaId(1).cuotaId(10)
                        .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                        .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                        .importe1(new BigDecimal("423000"))
                        .build()));
        when(catalogoGateway.diseno(2, 37, 520)).thenReturn(List.of());

        var candidatos = service.candidatos(seleccion(3, 7), 1, HOY, 37);

        assertThat(candidatos).hasSize(2);
        assertThat(candidatos.get(0).tipoChequeraId()).isEqualTo(519);
        assertThat(candidatos.get(0).disponible()).isTrue();
        assertThat(candidatos.get(0).valor()).isEqualByComparingTo("211500");
        assertThat(candidatos.get(1).tipoChequeraId()).isEqualTo(520);
        assertThat(candidatos.get(1).disponible()).isFalse();
        assertThat(candidatos.get(1).valor()).isEqualByComparingTo("0");
    }

    private TipoChequeraEmision tipo(int tipoChequeraId, String nombre) {
        return TipoChequeraEmision.builder()
                .tipoChequeraId(tipoChequeraId)
                .nombre(nombre)
                .sede("Mendoza")
                .geograficaId(1)
                .build();
    }
}
