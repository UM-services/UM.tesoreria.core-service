package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.usecases;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaLectivoCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSerie;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.SanitizeChequeraCuotaArancelUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCalculoGateway;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCuotaGateway;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaSerieGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RecalculateCuotaByUniqueIndexUseCaseImplTest {

    private static final Integer FACULTAD_ID = 2;
    private static final Integer TIPO_CHEQUERA_ID = 517;
    private static final Long CHEQUERA_SERIE_ID = 2788L;
    private static final Integer PRODUCTO_ID = 3;
    private static final Integer ALTERNATIVA_ID = 1;
    private static final Integer CUOTA_ID = 1;

    private final PoliticaArancelariaCuotaGateway cuotaGateway = mock(PoliticaArancelariaCuotaGateway.class);
    private final PoliticaArancelariaSerieGateway serieGateway = mock(PoliticaArancelariaSerieGateway.class);
    private final PoliticaArancelariaCalculoGateway calculoGateway = mock(PoliticaArancelariaCalculoGateway.class);
    private final SanitizeChequeraCuotaArancelUseCase sanitizeUseCase = mock(SanitizeChequeraCuotaArancelUseCase.class);

    private final RecalculateCuotaByUniqueIndexUseCaseImpl useCase = new RecalculateCuotaByUniqueIndexUseCaseImpl(
            cuotaGateway, serieGateway, calculoGateway, sanitizeUseCase);

    /** Snapshot (importe1/importe3) de cada cuota en el momento de persistirse. */
    private final List<PoliticaArancelariaCuota> persistidos = new ArrayList<>();

    private PoliticaArancelariaCuota.PoliticaArancelariaCuotaBuilder cuota(Long id, Integer cuotaId, String importe1, String importe2, String importe3) {
        return PoliticaArancelariaCuota.builder()
                .chequeraCuotaId(id)
                .facultadId(FACULTAD_ID)
                .tipoChequeraId(TIPO_CHEQUERA_ID)
                .chequeraSerieId(CHEQUERA_SERIE_ID)
                .productoId(PRODUCTO_ID)
                .alternativaId(ALTERNATIVA_ID)
                .cuotaId(cuotaId)
                .mes(1)
                .anho(2026)
                .arancelTipoId(46)
                .importe1(new BigDecimal(importe1)).importe1Original(new BigDecimal(importe1))
                .importe2(new BigDecimal(importe2)).importe2Original(new BigDecimal(importe2))
                .importe3(new BigDecimal(importe3)).importe3Original(new BigDecimal(importe3))
                .pagado((byte) 0).baja((byte) 0).manual((byte) 0).compensada((byte) 0);
    }

    /** Simula el saneamiento: aplica 50% y reporta corrección. */
    private void stubSaneamientoCorrige() {
        when(sanitizeUseCase.sanitize(any(), any(), any(), any())).thenAnswer(invocation -> {
            PoliticaArancelariaCuota cuota = invocation.getArgument(0);
            cuota.aplicarPorcentajeArancel(new BigDecimal("50"));
            return true;
        });
    }

    /** Simula un saneamiento que no encuentra diferencias. */
    private void stubSaneamientoSinCambios() {
        when(sanitizeUseCase.sanitize(any(), any(), any(), any())).thenAnswer(invocation -> false);
    }

    private void stubPersistencia() {
        doAnswer(invocation -> {
            List<PoliticaArancelariaCuota> cuotas = invocation.getArgument(0);
            cuotas.forEach(c -> persistidos.add(PoliticaArancelariaCuota.builder()
                    .chequeraCuotaId(c.getChequeraCuotaId())
                    .cuotaId(c.getCuotaId())
                    .importe1(c.getImporte1())
                    .importe3(c.getImporte3())
                    .build()));
            return null;
        }).when(cuotaGateway).saveAll(any());
    }

    private void stubSerie() {
        when(serieGateway.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(PoliticaArancelariaSerie.builder()
                        .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).chequeraSerieId(CHEQUERA_SERIE_ID)
                        .arancelTipoId(46).lectivoId(37).build()));
    }

    private void stubCuotas() {
        when(cuotaGateway.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID))
                .thenReturn(Optional.of(cuota(3167274L, 1, "325000.0000", "341250.0000", "357500.0000")
                        .vencimiento3(OffsetDateTime.now().minusDays(30)).build()));
        when(cuotaGateway.findCuotaActual(any(), any(), any(), any(), any(), any()))
                .thenReturn(Optional.of(cuota(3167281L, 8, "380000.0000", "391400.0000", "402800.0000")
                        .vencimiento3(OffsetDateTime.now().plusDays(30)).build()));
    }

    @Test
    void recalculaSobreLosImportesSaneadosYDevuelveElResultado() {
        stubCuotas();
        stubSerie();
        stubSaneamientoCorrige();
        stubPersistencia();

        var result = useCase.recalculateCuota(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID, 10);

        // La respuesta devuelve el recálculo: referencia saneada 190000, revisión saneada 178750 -> max = 190000
        assertThat(result.getImporte3()).isEqualByComparingTo("190000.0000");
        assertThat(result.getVencimiento3()).isAfter(OffsetDateTime.now());
    }

    @Test
    void devuelveElCodigoDeBarrasRecalculadoConElNuevoVencimiento() {
        var revision = cuota(3167274L, 1, "325000.0000", "341250.0000", "357500.0000")
                .vencimiento1(OffsetDateTime.now().minusDays(60))
                .vencimiento2(OffsetDateTime.now().minusDays(45))
                .vencimiento3(OffsetDateTime.now().minusDays(30))
                .build();
        when(cuotaGateway.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID))
                .thenReturn(Optional.of(revision));
        when(cuotaGateway.findCuotaActual(any(), any(), any(), any(), any(), any()))
                .thenReturn(Optional.of(cuota(3167281L, 8, "380000.0000", "391400.0000", "402800.0000")
                        .vencimiento1(OffsetDateTime.now().minusDays(30))
                        .vencimiento2(OffsetDateTime.now().minusDays(15))
                        .vencimiento3(OffsetDateTime.now().plusDays(30))
                        .build()));
        stubSerie();
        stubSaneamientoSinCambios();
        String codigoBarras = "2550235902550312261003172501012202609517021095170315";
        when(cuotaGateway.calcularCodigoBarras(revision)).thenReturn(codigoBarras);

        var result = useCase.recalculateCuota(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID,
                ALTERNATIVA_ID, CUOTA_ID, 10);

        assertThat(result.getCodigoBarras()).isEqualTo(codigoBarras);
        verify(cuotaGateway).calcularCodigoBarras(revision);
    }

    @Test
    void persisteLaSanitizacionDeRevisionYReferenciaPeroNoElRecalculo() {
        stubCuotas();
        stubSerie();
        stubSaneamientoCorrige();
        stubPersistencia();

        useCase.recalculateCuota(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID, 10);

        assertThat(persistidos).hasSize(2);
        // Revisión (cuota 1): se persiste saneada… importe3 = 178750 (NO el 190000 del recálculo)
        assertThat(persistidos.get(0).getCuotaId()).isEqualTo(1);
        assertThat(persistidos.get(0).getImporte1()).isEqualByComparingTo("162500.0000");
        assertThat(persistidos.get(0).getImporte3()).isEqualByComparingTo("178750.0000");
        // Referencia (cuota 8): se persiste saneada
        assertThat(persistidos.get(1).getCuotaId()).isEqualTo(8);
        assertThat(persistidos.get(1).getImporte1()).isEqualByComparingTo("190000.0000");
    }

    @Test
    void noPersisteSiElCalculoYaCorresponde() {
        stubCuotas();
        stubSerie();
        stubSaneamientoSinCambios();

        useCase.recalculateCuota(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID, 10);

        verify(cuotaGateway, never()).saveAll(any());
    }

    @Test
    void corteTempranoNoSaneaNiPersiste() {
        when(cuotaGateway.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID))
                .thenReturn(Optional.of(cuota(3167274L, 1, "325000.0000", "341250.0000", "357500.0000")
                        .vencimiento3(OffsetDateTime.now().plusDays(5)).build()));

        var result = useCase.recalculateCuota(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID, 10);

        assertThat(result.getImporte1()).isEqualByComparingTo("325000.0000");
        verify(sanitizeUseCase, never()).sanitize(any(), any(), any(), any());
        verify(cuotaGateway, never()).saveAll(any());
    }

    @Test
    void noPersisteCuotasPagadasAunqueHayaCorreccion() {
        when(cuotaGateway.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID))
                .thenReturn(Optional.of(cuota(3167274L, 1, "325000.0000", "341250.0000", "357500.0000")
                        .vencimiento3(OffsetDateTime.now().minusDays(30)).pagado((byte) 1).build()));
        when(cuotaGateway.findCuotaActual(any(), any(), any(), any(), any(), any()))
                .thenReturn(Optional.of(cuota(3167281L, 8, "380000.0000", "391400.0000", "402800.0000")
                        .vencimiento3(OffsetDateTime.now().plusDays(30)).pagado((byte) 1).build()));
        stubSerie();
        stubSaneamientoCorrige();

        useCase.recalculateCuota(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID, 10);

        verify(cuotaGateway, never()).saveAll(any());
    }

    @Test
    void noPersisteCuotasDeBajaAunqueHayaCorreccion() {
        when(cuotaGateway.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID))
                .thenReturn(Optional.of(cuota(3167274L, 1, "325000.0000", "341250.0000", "357500.0000")
                        .vencimiento3(OffsetDateTime.now().minusDays(30)).baja((byte) 1).build()));
        when(cuotaGateway.findCuotaActual(any(), any(), any(), any(), any(), any()))
                .thenReturn(Optional.of(cuota(3167281L, 8, "380000.0000", "391400.0000", "402800.0000")
                        .vencimiento3(OffsetDateTime.now().plusDays(30)).baja((byte) 1).build()));
        stubSerie();
        stubSaneamientoCorrige();

        useCase.recalculateCuota(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID, 10);

        verify(cuotaGateway, never()).saveAll(any());
    }

    @Test
    void armaLaCuotaSinteticaDesdeLectivoConLosDatosDeIdentidadNecesarios() {
        when(cuotaGateway.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID))
                .thenReturn(Optional.empty());
        when(cuotaGateway.findCuotaActual(any(), any(), any(), any(), any(), any()))
                .thenReturn(Optional.empty());
        when(calculoGateway.findLectivoIdByFecha(any())).thenReturn(37);
        var vencimientoBase = OffsetDateTime.now().minusDays(1);
        var lectivoCuota = PoliticaArancelariaLectivoCuota.builder()
                .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).productoId(PRODUCTO_ID)
                .alternativaId(ALTERNATIVA_ID).cuotaId(CUOTA_ID).mes(1).anho(2027).tramoId(2)
                .importe1(new BigDecimal("325000.0000")).importe2(new BigDecimal("341250.0000"))
                .importe3(new BigDecimal("357500.0000"))
                .vencimiento1(vencimientoBase.minusDays(30))
                .vencimiento2(vencimientoBase.minusDays(15))
                .vencimiento3(vencimientoBase)
                .build();
        when(calculoGateway.findLectivoCuotaPorFecha(any(), any(), any(), any(), any(), any())).thenReturn(Optional.of(lectivoCuota));
        stubSerie();
        stubSaneamientoSinCambios();
        String codigoBarras = "2550235902550312261003172501012202609517021095170315";
        when(cuotaGateway.calcularCodigoBarras(any())).thenReturn(codigoBarras);

        var result = useCase.recalculateCuota(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID,
                ALTERNATIVA_ID, CUOTA_ID, 10);

        assertThat(result.getChequeraSerieId()).isEqualTo(CHEQUERA_SERIE_ID);
        assertThat(result.getMes()).isEqualTo(1);
        assertThat(result.getAnho()).isEqualTo(2027);
        assertThat(result.getTramoId()).isEqualTo(2);
        assertThat(result.getCodigoBarras()).isEqualTo(codigoBarras);
    }

    @Test
    void noCalculaCodigoDeBarrasSiLaCuotaSinteticaNoTieneDatosSuficientes() {
        when(cuotaGateway.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID))
                .thenReturn(Optional.empty());
        when(cuotaGateway.findCuotaActual(any(), any(), any(), any(), any(), any()))
                .thenReturn(Optional.empty());
        when(calculoGateway.findLectivoIdByFecha(any())).thenReturn(37);
        var vencimientoBase = OffsetDateTime.now().minusDays(1);
        var lectivoCuota = PoliticaArancelariaLectivoCuota.builder()
                .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).productoId(PRODUCTO_ID)
                .alternativaId(ALTERNATIVA_ID).cuotaId(CUOTA_ID)
                .importe1(new BigDecimal("325000.0000")).importe2(new BigDecimal("341250.0000"))
                .importe3(new BigDecimal("357500.0000"))
                .vencimiento1(vencimientoBase.minusDays(30))
                .vencimiento2(vencimientoBase.minusDays(15))
                .vencimiento3(vencimientoBase)
                .build();
        when(calculoGateway.findLectivoCuotaPorFecha(any(), any(), any(), any(), any(), any())).thenReturn(Optional.of(lectivoCuota));
        stubSerie();
        stubSaneamientoSinCambios();

        var result = useCase.recalculateCuota(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID,
                ALTERNATIVA_ID, CUOTA_ID, 10);

        assertThat(result.getCodigoBarras()).isNull();
        verify(cuotaGateway, never()).calcularCodigoBarras(any());
    }

    @Test
    void pasaLaBecaDeLaSerieAlSaneamiento() {
        stubCuotas();
        when(serieGateway.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(PoliticaArancelariaSerie.builder()
                        .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).chequeraSerieId(CHEQUERA_SERIE_ID)
                        .arancelTipoId(46).lectivoId(37).becaPorcentaje(new BigDecimal("0.50")).build()));
        stubSaneamientoSinCambios();
        var captor = ArgumentCaptor.forClass(BigDecimal.class);

        useCase.recalculateCuota(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID,
                CUOTA_ID, 10);

        verify(sanitizeUseCase, times(2)).sanitize(any(), any(), any(), captor.capture());
        assertThat(captor.getAllValues()).allMatch(beca -> beca.compareTo(new BigDecimal("0.50")) == 0);
    }

    @Test
    void persisteSoloLaReferenciaSiLaRevisionYaEstaSaneada() {
        stubCuotas();
        stubSerie();
        // La revisión ya está bien; la referencia no.
        when(sanitizeUseCase.sanitize(any(), any(), any(), any())).thenAnswer(invocation -> {
            PoliticaArancelariaCuota cuota = invocation.getArgument(0);
            if (cuota.getCuotaId() == 8) {
                cuota.aplicarPorcentajeArancel(new BigDecimal("50"));
                return true;
            }
            return false;
        });
        stubPersistencia();

        useCase.recalculateCuota(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, PRODUCTO_ID, ALTERNATIVA_ID, CUOTA_ID, 10);

        assertThat(persistidos).hasSize(1);
        assertThat(persistidos.get(0).getCuotaId()).isEqualTo(8);
    }

}
