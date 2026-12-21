package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.service.ArancelPorcentajeService;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.domain.model.ArancelPorcentaje;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ReferenciaCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SeleccionReferencia;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.application.service.LectivoCuotaService;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.model.LectivoCuota;
import um.tesoreria.core.hexagonal.lectivo.application.service.LectivoService;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraLectivoSede;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.TipoChequeraLectivoSedeUseCase;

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

    private final ChequeraCuotaService chequeraCuotaService = mock(ChequeraCuotaService.class);
    private final ChequeraSerieService chequeraSerieService = mock(ChequeraSerieService.class);
    private final LectivoCuotaService lectivoCuotaService = mock(LectivoCuotaService.class);
    private final LectivoService lectivoService = mock(LectivoService.class);
    private final ArancelPorcentajeService arancelPorcentajeService =
            mock(ArancelPorcentajeService.class);
    private final TipoChequeraLectivoSedeUseCase tipoChequeraLectivoSedeService =
            mock(TipoChequeraLectivoSedeUseCase.class);

    private final CuotaReferenciaService service = new CuotaReferenciaService(
            chequeraCuotaService, chequeraSerieService, lectivoCuotaService, lectivoService,
            arancelPorcentajeService, tipoChequeraLectivoSedeService);

    @BeforeEach
    void limpiarCache() {
        service.invalidar();
    }

    private SeleccionReferencia seleccion(int productoId, int cuotaId) {
        return new SeleccionReferencia(new BigDecimal("41795730"), 1, 2, 2, 1, 30871L,
                productoId, cuotaId, 2, 2, BigDecimal.ZERO);
    }

    private ChequeraSerie serie() {
        return ChequeraSerie.builder()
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

    private ChequeraCuota cuota(int productoId, int cuotaId, String vencimiento1,
                                String vencimiento2, String importe1Original) {
        return ChequeraCuota.builder()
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
        when(arancelPorcentajeService.findByUnique(anyInt(), anyInt()))
                .thenReturn(ArancelPorcentaje.builder().porcentaje(new BigDecimal("50")).build());
    }

    @Test
    void usaLaCuotaRealDeLaMismaSerie() {
        porcentajeArancelCincuenta();
        when(chequeraSerieService.findByUnique(2, 2, 30871L)).thenReturn(serie());
        when(chequeraCuotaService.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
                2, 2, 30871L, 1)).thenReturn(List.of(
                cuota(3, 8, "2026-12-10T00:00:00Z", "2026-12-31T00:00:00Z", "352000")));
        when(lectivoCuotaService.findAllByFacultadLectivoTipo(2, 37, 2)).thenReturn(List.of());

        ReferenciaCuota referencia = service.resolver(seleccion(3, 7), HOY, 37);

        assertThat(referencia.regla()).isEqualTo("MISMO_PRODUCTO");
        assertThat(referencia.origen()).isEqualTo("MISMA_SERIE");
        assertThat(referencia.key()).isEqualTo("2.2.30871.3.1.8");
        assertThat(referencia.valor()).isEqualByComparingTo("176000");
    }

    @Test
    void usaElDisenoCuandoNoHayCuotaRealEnLaMismaSerie() {
        porcentajeArancelCincuenta();
        when(chequeraSerieService.findByUnique(2, 2, 30871L)).thenReturn(serie());
        when(chequeraCuotaService.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
                2, 2, 30871L, 1)).thenReturn(List.of());
        when(lectivoCuotaService.findAllByFacultadLectivoTipo(2, 37, 2)).thenReturn(List.of(
                LectivoCuota.builder()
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
        when(chequeraSerieService.findByUnique(2, 2, 30871L)).thenReturn(serie());
        when(chequeraCuotaService.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
                2, 2, 30871L, 1)).thenReturn(List.of());
        when(lectivoCuotaService.findAllByFacultadLectivoTipo(2, 37, 2)).thenReturn(List.of(
                LectivoCuota.builder()
                        .facultadId(2).lectivoId(37).tipoChequeraId(2).productoId(3)
                        .alternativaId(1).cuotaId(10)
                        .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                        .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                        .importe1(new BigDecimal("423000"))
                        .build()));

        service.resolver(seleccion(3, 7), HOY, 37);
        service.resolver(seleccion(3, 7), HOY, 37);

        verify(chequeraSerieService, times(1)).findByUnique(2, 2, 30871L);
        verify(arancelPorcentajeService, times(1)).findByUnique(anyInt(), anyInt());

        service.invalidar();
        service.resolver(seleccion(3, 7), HOY, 37);
        verify(chequeraSerieService, times(2)).findByUnique(2, 2, 30871L);
        verify(arancelPorcentajeService, times(2)).findByUnique(anyInt(), anyInt());
    }

    @Test
    void usaElDisenoDelTipoManual() {
        porcentajeArancelCincuenta();
        when(chequeraSerieService.findByUnique(2, 2, 30871L)).thenReturn(serie());
        when(chequeraCuotaService.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
                2, 2, 30871L, 1)).thenReturn(List.of());
        when(lectivoCuotaService.findAllByFacultadLectivoTipo(2, 37, 519)).thenReturn(List.of(
                LectivoCuota.builder()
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
        when(tipoChequeraLectivoSedeService.findAllByDisenho(2, 37, 1))
                .thenReturn(List.of(tipo(519, "Tipo 519"), tipo(520, "Tipo 520")));
        when(lectivoCuotaService.findAllByFacultadLectivoTipo(2, 37, 519)).thenReturn(List.of(
                LectivoCuota.builder()
                        .facultadId(2).lectivoId(37).tipoChequeraId(519).productoId(3)
                        .alternativaId(1).cuotaId(10)
                        .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                        .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                        .importe1(new BigDecimal("423000"))
                        .build()));
        when(lectivoCuotaService.findAllByFacultadLectivoTipo(2, 37, 520)).thenReturn(List.of());

        var candidatos = service.candidatos(seleccion(3, 7), 1, HOY, 37);

        assertThat(candidatos).hasSize(2);
        assertThat(candidatos.get(0).tipoChequeraId()).isEqualTo(519);
        assertThat(candidatos.get(0).disponible()).isTrue();
        assertThat(candidatos.get(0).valor()).isEqualByComparingTo("211500");
        assertThat(candidatos.get(1).tipoChequeraId()).isEqualTo(520);
        assertThat(candidatos.get(1).disponible()).isFalse();
        assertThat(candidatos.get(1).valor()).isEqualByComparingTo("0");
    }

    private TipoChequeraLectivoSede tipo(int tipoChequeraId, String nombre) {
        TipoChequeraLectivoSede tipo = new TipoChequeraLectivoSede();
        tipo.setTipoChequeraId(tipoChequeraId);
        tipo.setNombre(nombre);
        tipo.setSede("Mendoza");
        tipo.setGeograficaId(1);
        tipo.setFacultadId(2);
        tipo.setLectivoId(37);
        return tipo;
    }
}
