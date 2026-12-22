package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaInconsistencia;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePersona;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieTipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.exception.CodigosBarrasInconsistentesException;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CanalGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CuotaDeuda;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.DebitoPendiente;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.FilaPublicacionSantander;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.InconsistenciaGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.PreviewGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.SeveridadInconsistencia;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.ResultadoGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.ResultadoOperacionDebito;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.SolicitudAnulacion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.SolicitudGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.SolicitudReprogramacion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.TipoPublicacionSantander;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.CuotaDeudaRepository;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.DebitoGeneracionRepository;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.PagarFileGenerator;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.PayPerTicFileGenerator;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.SantanderEfectivoFileGenerator;
import um.tesoreria.core.util.CuitTool;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GeneracionArchivoServiceTest {

    @Mock
    private CuotaDeudaRepository cuotaDeudaRepository;
    @Mock
    private DebitoGeneracionRepository debitoGeneracionRepository;
    @Mock
    private PagarFileGenerator pagarFileGenerator;
    @Mock
    private PayPerTicFileGenerator payPerTicFileGenerator;
    @Mock
    private SantanderEfectivoFileGenerator santanderEfectivoFileGenerator;
    @Mock
    private ChequeraCuotaService chequeraCuotaService;
    @Mock
    private ChequeraSerieService chequeraSerieService;
    @Mock
    private ChequeraPagoService chequeraPagoService;

    private GeneracionArchivoService service;

    @BeforeEach
    void setUp() {
        service = new GeneracionArchivoService(cuotaDeudaRepository, debitoGeneracionRepository,
                pagarFileGenerator, payPerTicFileGenerator, santanderEfectivoFileGenerator, chequeraCuotaService,
                chequeraSerieService, chequeraPagoService);
        when(chequeraSerieService.findByUnique(any(), any(), any())).thenReturn(ChequeraSerie.builder()
                .documentoId(12345678)
                .personaId(new BigDecimal("45719365"))
                .tipoChequera(ChequeraSerieTipoChequera.builder().claseChequeraId(1).build())
                .build());
        when(chequeraCuotaService.findByUnique(any(), any(), any(), any(), any(), any()))
                .thenAnswer(invocation -> ChequeraCuota.builder()
                        .chequeraCuotaId(99L)
                        .facultadId(6)
                        .tipoChequeraId(2)
                        .chequeraSerieId(123L)
                        .productoId(1)
                        .alternativaId(1)
                        .cuotaId(invocation.getArgument(5))
                        .vencimiento1(OffsetDateTime.parse("2026-03-15T00:00:00Z"))
                        .vencimiento2(OffsetDateTime.parse("2026-03-25T00:00:00Z"))
                        .vencimiento3(OffsetDateTime.parse("2026-04-04T00:00:00Z"))
                        .importe1(new BigDecimal("123.45"))
                        .baja(invocation.getArgument(5).equals(2) ? (byte) 1 : (byte) 0)
                        .build());
        when(chequeraPagoService.isPagado(any(), any(), any(), any(), any(), any())).thenReturn(false);
    }

    @Test
    void generaDebitoDirectoYMarcaSoloLosDebitosIncluidos() {
        when(debitoGeneracionRepository.findPendientes(any(), any(), eq(false), eq(false), eq(2)))
                .thenReturn(List.of(debito(1L, 1, "721234567890123456789"),
                        debito(2L, 2, "0720000012345678901234")));

        ResultadoGeneracion resultado = service.generar(solicitud(CanalGeneracion.DEBITO_DIRECTO));

        assertThat(resultado.registros()).isEqualTo(1);
        assertThat(resultado.total()).isEqualByComparingTo(new BigDecimal("123.45"));
        assertThat(new String(resultado.bytes(), StandardCharsets.ISO_8859_1)).startsWith("30518594466");
        verify(debitoGeneracionRepository).marcarFechaEnvio(eq(1L), any());
        verify(debitoGeneracionRepository, never()).marcarFechaEnvio(eq(2L), any());
        verify(debitoGeneracionRepository).actualizarCbu(eq(1L), eq("0721234567890123456789"));
    }

    @Test
    void generaSantanderEfectivoSoloConLasCuotasPublicables() {
        OffsetDateTime futuro = OffsetDateTime.now().plusDays(15);
        when(cuotaDeudaRepository.findAllByRango(any(), any())).thenReturn(List.of(
                cuotaSantander(1, futuro, new BigDecimal("123.45")),
                cuotaPagada(2, futuro),
                cuotaSantander(3, futuro, BigDecimal.ZERO)));
        when(santanderEfectivoFileGenerator.generar(any(), any())).thenReturn(new byte[]{1, 2, 3});

        ResultadoGeneracion resultado = service.generar(solicitud(CanalGeneracion.SANTANDER_EFECTIVO));

        assertThat(resultado.registros()).isEqualTo(1);
        assertThat(resultado.total()).isEqualByComparingTo("123.45");
        assertThat(resultado.filename()).startsWith("SantanderEfectivo_").endsWith(".xlsx");
        assertThat(resultado.contentType()).contains("spreadsheetml");
        assertThat(resultado.bytes()).containsExactly(1, 2, 3);
        ArgumentCaptor<List<FilaPublicacionSantander>> filas = ArgumentCaptor.forClass(List.class);
        verify(santanderEfectivoFileGenerator).generar(filas.capture(), any());
        assertThat(filas.getValue()).hasSize(1);
        FilaPublicacionSantander fila = filas.getValue().get(0);
        assertThat(fila.nombre()).isEqualTo("PEREZ JUAN");
        assertThat(fila.numeroCliente()).isEqualTo("45719365");
        assertThat(fila.cuit()).isEqualTo(CuitTool.generar("45719365", null));
        assertThat(fila.tipoDocumento()).isEqualTo("FC");
        assertThat(fila.operacion()).isEqualTo("Alta");
    }

    @Test
    void santanderEfectivoIncluyeLasCuotasDePeriodosPasadosMientrasNoEstenPagadasNiDeBaja() {
        OffsetDateTime pasado = OffsetDateTime.now().minusMonths(6);
        CuotaDeuda deBaja = cuotaSantander(3, pasado, new BigDecimal("30.00"));
        deBaja.setBaja((byte) 1);
        when(cuotaDeudaRepository.findAllByRango(any(), any())).thenReturn(List.of(
                cuotaSantander(1, pasado, new BigDecimal("10.00")),
                cuotaPagada(2, pasado),
                deBaja));

        PreviewGeneracion preview = service.preview(solicitud(CanalGeneracion.SANTANDER_EFECTIVO));

        assertThat(preview.registros()).isEqualTo(1);
        assertThat(preview.total()).isEqualByComparingTo("10.00");
        assertThat(preview.excluidos()).isEqualTo(2);
        assertThat(preview.inconsistencias()).extracting("descripcion")
                .containsExactlyInAnyOrder("La cuota está pagada", "La cuota está dada de baja");
    }

    @Test
    void santanderEfectivoNoConsultaCadaChequeraPorSeparado() {
        OffsetDateTime futuro = OffsetDateTime.now().plusDays(15);
        when(cuotaDeudaRepository.findAllByRango(any(), any())).thenReturn(List.of(
                cuotaSantander(1, futuro, new BigDecimal("10.00")),
                cuotaSantander(2, futuro, new BigDecimal("20.00"))));

        service.preview(solicitud(CanalGeneracion.SANTANDER_EFECTIVO));

        verify(chequeraSerieService, never()).findByUnique(any(), any(), any());
    }

    @Test
    void santanderEfectivoSinFiltroGeneraTodasLasPersonasDelRango() {
        OffsetDateTime futuro = OffsetDateTime.now().plusDays(15);
        when(cuotaDeudaRepository.findAllByRango(any(), any())).thenReturn(List.of(
                cuotaSantander(1, futuro, new BigDecimal("10.00")),
                cuotaSantander(2, futuro, new BigDecimal("20.00")),
                cuotaDePersona(1, new BigDecimal("111"), 1, futuro, new BigDecimal("30.00"))));

        PreviewGeneracion preview = service.preview(solicitud(CanalGeneracion.SANTANDER_EFECTIVO));

        assertThat(preview.registros()).isEqualTo(3);
        assertThat(preview.total()).isEqualByComparingTo("60.00");
    }

    @Test
    void santanderEfectivoConFiltroDePersonaGeneraSoloSusCuotas() {
        OffsetDateTime futuro = OffsetDateTime.now().plusDays(15);
        when(cuotaDeudaRepository.findAllByRango(any(), any())).thenReturn(List.of(
                cuotaSantander(1, futuro, new BigDecimal("10.00")),
                cuotaSantander(2, futuro, new BigDecimal("20.00")),
                cuotaDePersona(1, new BigDecimal("111"), 1, futuro, new BigDecimal("30.00")),
                cuotaDePersona(1, new BigDecimal("45719365"), 2, futuro, new BigDecimal("40.00"))));
        when(santanderEfectivoFileGenerator.generar(any(), any())).thenReturn(new byte[]{1});

        ResultadoGeneracion resultado = service.generar(
                solicitudConFiltro(new BigDecimal("45719365"), 1));

        assertThat(resultado.registros()).isEqualTo(2);
        assertThat(resultado.total()).isEqualByComparingTo("30.00");
    }

    @Test
    void santanderEfectivoConFiltroDePersonaSinCuotasNoGeneraFilas() {
        when(cuotaDeudaRepository.findAllByRango(any(), any())).thenReturn(List.of(
                cuotaSantander(1, OffsetDateTime.now().plusDays(15), new BigDecimal("10.00"))));

        PreviewGeneracion preview = service.preview(solicitudConFiltro(new BigDecimal("1"), 1));

        assertThat(preview.registros()).isZero();
        assertThat(preview.excluidos()).isZero();
    }

    @Test
    void santanderEfectivoExigeElTipoDeDocumentoJuntoConElNumeroDePersona() {
        assertThatThrownBy(() -> service.preview(solicitudConFiltro(new BigDecimal("45719365"), null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tipo de documento");
    }

    @Test
    void previewDeSantanderEfectivoInformaLasCuotasExcluidasConSuMotivo() {
        OffsetDateTime futuro = OffsetDateTime.now().plusDays(15);
        when(cuotaDeudaRepository.findAllByRango(any(), any())).thenReturn(List.of(
                cuotaSantander(1, futuro, new BigDecimal("123.45")),
                cuotaPagada(2, futuro)));

        PreviewGeneracion preview = service.preview(solicitud(CanalGeneracion.SANTANDER_EFECTIVO));

        assertThat(preview.registros()).isEqualTo(1);
        assertThat(preview.excluidos()).isEqualTo(1);
        assertThat(preview.total()).isEqualByComparingTo("123.45");
        assertThat(preview.inconsistencias()).hasSize(1);
        assertThat(preview.inconsistencias().get(0).descripcion()).contains("pagada");
        verify(santanderEfectivoFileGenerator, never()).generar(any(), any());
    }

    @Test
    void previewDeSantanderEfectivoResumeLosMotivosConMuchasCuotasYDetallaSoloLasPrimeras() {
        OffsetDateTime futuro = OffsetDateTime.now().plusDays(15);
        List<CuotaDeuda> cuotas = new java.util.ArrayList<>();
        cuotas.add(cuotaSantander(1, futuro, new BigDecimal("10.00")));
        for (int i = 2; i <= 31; i++) {
            cuotas.add(cuotaPagada(i, futuro));
        }
        CuotaDeuda deBaja = cuotaSantander(40, futuro, new BigDecimal("10.00"));
        deBaja.setBaja((byte) 1);
        cuotas.add(deBaja);
        when(cuotaDeudaRepository.findAllByRango(any(), any())).thenReturn(cuotas);

        PreviewGeneracion preview = service.preview(solicitud(CanalGeneracion.SANTANDER_EFECTIVO));

        assertThat(preview.registros()).isEqualTo(1);
        assertThat(preview.excluidos()).isEqualTo(31);
        // 1 resumen + 20 detalles de pagadas, y la única de baja sin resumen
        assertThat(preview.inconsistencias()).hasSize(22);
        assertThat(preview.inconsistencias().get(0).descripcion()).startsWith("30 cuotas: La cuota está pagada");
        assertThat(preview.inconsistencias().get(0).chequeraCuotaId()).isNull();
        assertThat(preview.inconsistencias().get(21).descripcion()).isEqualTo("La cuota está dada de baja");
    }

    @Test
    void santanderEfectivoGeneraConElTipoDePublicacionPedidoYOnlineSiNoSeIndica() {
        when(cuotaDeudaRepository.findAllByRango(any(), any())).thenReturn(List.of(
                cuotaSantander(1, OffsetDateTime.now().plusDays(15), new BigDecimal("10.00"))));
        when(santanderEfectivoFileGenerator.generar(any(), any())).thenReturn(new byte[]{1});

        service.generar(solicitud(CanalGeneracion.SANTANDER_EFECTIVO));
        service.generar(new SolicitudGeneracion(CanalGeneracion.SANTANDER_EFECTIVO,
                OffsetDateTime.parse("2026-03-01T00:00:00Z"), OffsetDateTime.parse("2026-03-31T23:59:59Z"),
                null, false, false, BigDecimal.ZERO, null, null, TipoPublicacionSantander.BATCH));

        ArgumentCaptor<TipoPublicacionSantander> tipo = ArgumentCaptor.forClass(TipoPublicacionSantander.class);
        verify(santanderEfectivoFileGenerator, times(2)).generar(any(), tipo.capture());
        assertThat(tipo.getAllValues()).containsExactly(TipoPublicacionSantander.ONLINE,
                TipoPublicacionSantander.BATCH);
    }

    @Test
    void santanderEfectivoUsaElCuitDeLaPersonaYElSexoParaGenerarlo() {
        CuotaDeuda cuota = cuotaSantander(1, OffsetDateTime.now().plusDays(15), new BigDecimal("50.00"));
        cuota.setPersonaCuit("20-45719365-4");
        cuota.setPersonaSexo("M");
        when(cuotaDeudaRepository.findAllByRango(any(), any())).thenReturn(List.of(cuota));
        when(santanderEfectivoFileGenerator.generar(any(), any())).thenReturn(new byte[0]);

        service.generar(solicitud(CanalGeneracion.SANTANDER_EFECTIVO));

        ArgumentCaptor<List<FilaPublicacionSantander>> filas = ArgumentCaptor.forClass(List.class);
        verify(santanderEfectivoFileGenerator).generar(filas.capture(), any());
        assertThat(filas.getValue().get(0).cuit()).isEqualTo("20457193654");
    }

    @Test
    void santanderEfectivoExcluyeLaCuotaSiNoSeEncuentraLaPersona() {
        when(cuotaDeudaRepository.findAllByRango(any(), any())).thenReturn(List.of(
                cuotaDePersona(1, null, null, OffsetDateTime.now().plusDays(15), new BigDecimal("50.00"))));

        PreviewGeneracion preview = service.preview(solicitud(CanalGeneracion.SANTANDER_EFECTIVO));

        assertThat(preview.registros()).isZero();
        assertThat(preview.inconsistencias().get(0).descripcion()).contains("persona");
    }

    @Test
    void anularOmiteLosDebitosQueYaTienenPago() {
        when(debitoGeneracionRepository.findByFechaEnvio(any(), eq(false), eq(false), eq(2)))
                .thenReturn(List.of(debito(1L, 1, "0720000012345678901234"),
                        debito(2L, 2, "0720000012345678901234")));
        when(chequeraPagoService.isPagado(any(), any(), any(), any(), any(), eq(2))).thenReturn(true);

        ResultadoOperacionDebito resultado = service.anular(new SolicitudAnulacion(
                CanalGeneracion.DEBITO_DIRECTO, OffsetDateTime.parse("2026-03-15T00:00:00Z"),
                false, false));

        assertThat(resultado.registros()).isEqualTo(1);
        assertThat(resultado.omitidos()).isEqualTo(1);
        verify(debitoGeneracionRepository).marcarFechaEnvio(eq(1L), isNull());
        verify(debitoGeneracionRepository, never()).marcarFechaEnvio(eq(2L), isNull());
    }

    @Test
    void reprogramarActualizaLaCuotaYLosDebitosAsociados() {
        OffsetDateTime nuevaFecha = OffsetDateTime.parse("2026-04-01T00:00:00Z");
        when(debitoGeneracionRepository.findPendientes(any(), any(), eq(false), eq(false), eq(2)))
                .thenReturn(List.of(debito(1L, 1, "0720000012345678901234")));
        when(debitoGeneracionRepository.findAllAsociados(any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of(debito(1L, 1, "0720000012345678901234")));

        ResultadoOperacionDebito resultado = service.reprogramar(new SolicitudReprogramacion(
                OffsetDateTime.parse("2026-03-01T00:00:00Z"),
                OffsetDateTime.parse("2026-03-31T23:59:59Z"), false, false, nuevaFecha));

        assertThat(resultado.registros()).isEqualTo(1);
        assertThat(resultado.omitidos()).isZero();
        ArgumentCaptor<ChequeraCuota> cuota = ArgumentCaptor.forClass(ChequeraCuota.class);
        verify(chequeraCuotaService).update(cuota.capture(), eq(99L));
        assertThat(cuota.getValue().getVencimiento1()).isEqualTo(nuevaFecha);
        assertThat(cuota.getValue().getVencimiento2()).isEqualTo(nuevaFecha.plusDays(1));
        assertThat(cuota.getValue().getVencimiento3()).isEqualTo(OffsetDateTime.parse("2026-04-04T00:00:00Z"));
        verify(debitoGeneracionRepository).actualizarFechaVencimiento(1L, nuevaFecha);
    }

    @Test
    void previewPmcReportaElCodigoDeBarrasEnCero() {
        when(cuotaDeudaRepository.findAllByGrupoRango(eq(1), any(), any()))
                .thenReturn(List.of(cuotaPmc59240("2550259200040912260600000001012202600000021000000310")));

        var preview = service.preview(solicitudPmc());

        assertThat(preview.registros()).isEqualTo(1);
        assertThat(preview.inconsistencias())
                .anySatisfy(inconsistencia -> assertThat(inconsistencia.descripcion())
                        .contains("importe del 1er vencimiento"));
    }

    @Test
    void generarPmcSeBloqueaSiElCodigoDeBarrasEsInconsistente() {
        when(cuotaDeudaRepository.findAllByGrupoRango(eq(1), any(), any()))
                .thenReturn(List.of(cuotaPmc59240("2550259200040912260600000001012202600000021000000310")));

        assertThatThrownBy(() -> service.generar(solicitudPmc()))
                .isInstanceOfSatisfying(CodigosBarrasInconsistentesException.class, exception -> {
                    assertThat(exception.getMessage())
                            .contains("código de barras inconsistente")
                            .contains("Chequera 40")
                            .contains("Cuota 6");
                    assertThat(exception.getInconsistencias()).isNotEmpty();
                    assertThat(exception.getInconsistencias().get(0).referencia()).isNotNull();
                    assertThat(exception.getInconsistencias().get(0).referencia().chequeraSerieId())
                            .isEqualTo(40L);
                    assertThat(exception.getInconsistencias().get(0).referencia().cuotaId()).isEqualTo(6);
                });
    }

    @Test
    void generaPmcConCodigoDeBarrasConsistente() {
        String codigoBarras = "2550235902550312261003172501012202609518021095170315";
        when(cuotaDeudaRepository.findAllByGrupoRango(eq(1), any(), any()))
                .thenReturn(List.of(cuotaPmc3592550(codigoBarras)));

        ResultadoGeneracion resultado = service.generar(solicitudPmc());

        assertThat(resultado.registros()).isEqualTo(1);
        assertThat(resultado.total()).isEqualByComparingTo("317250.0000");
        assertThat(new String(resultado.bytes(), StandardCharsets.ISO_8859_1)).contains(codigoBarras);
    }

    @Test
    void inconsistenciasPeriodoInformaBarcodeYReglasLegacyConLaReferenciaDeLaCuota() {
        ChequeraCuota conImporteExcedido = ChequeraCuota.builder()
                .chequeraCuotaId(555L)
                .facultadId(1).tipoChequeraId(2).chequeraSerieId(14160L)
                .productoId(1).alternativaId(1).cuotaId(2)
                .importe1(new BigDecimal("1000.00")).importe1Original(new BigDecimal("10.00"))
                .importe2(new BigDecimal("1100.00")).importe2Original(new BigDecimal("11.00"))
                .importe3(new BigDecimal("1200.00")).importe3Original(new BigDecimal("12.00"))
                .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2027-01-31T00:00:00Z"))
                .chequeraSerie(um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaChequeraSerie.builder()
                        .personaId(new BigDecimal("45719365"))
                        .documentoId(1)
                        .persona(um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaSeriePersona.builder()
                                .apellido("Pérez").nombre("Juan").build())
                        .build())
                .build();
        when(chequeraCuotaService.findAllInconsistenciasResumen(any(), any()))
                .thenReturn(List.of(new ChequeraCuotaInconsistencia(
                        555L, 1L, 1, 2, 14160L, 1, 1, 2, 11, 2026,
                        OffsetDateTime.parse("2026-12-10T00:00:00Z"),
                        OffsetDateTime.parse("2026-12-31T00:00:00Z"),
                        OffsetDateTime.parse("2027-01-31T00:00:00Z"),
                        new BigDecimal("1000.00"), new BigDecimal("1100.00"), new BigDecimal("1200.00"),
                        new BigDecimal("10.00"), new BigDecimal("11.00"), new BigDecimal("12.00"),
                        "2550259200040912260600000001012202600000021000000310")));
        when(chequeraCuotaService.findAllById(any())).thenReturn(List.of(conImporteExcedido));

        List<InconsistenciaGeneracion> resultado = service.inconsistenciasPeriodo(
                OffsetDateTime.parse("2026-12-01T00:00:00Z"),
                OffsetDateTime.parse("2026-12-31T23:59:59Z"));

        assertThat(resultado).anySatisfy(inconsistencia -> {
            assertThat(inconsistencia.descripcion()).contains("importe mayor a 49 veces el original");
            assertThat(inconsistencia.referencia()).isNotNull();
            assertThat(inconsistencia.referencia().personaNombre()).isEqualTo("Pérez, Juan");
            assertThat(inconsistencia.referencia().chequeraSerieId()).isEqualTo(14160L);
        });
        assertThat(resultado).anySatisfy(inconsistencia ->
                assertThat(inconsistencia.severidad()).isEqualTo(SeveridadInconsistencia.BLOQUEANTE));
    }

    private SolicitudGeneracion solicitud(CanalGeneracion canal) {
        return new SolicitudGeneracion(canal, OffsetDateTime.parse("2026-03-01T00:00:00Z"),
                OffsetDateTime.parse("2026-03-31T23:59:59Z"), null, false, false, BigDecimal.ZERO);
    }

    private SolicitudGeneracion solicitudConFiltro(BigDecimal personaId, Integer documentoId) {
        return new SolicitudGeneracion(CanalGeneracion.SANTANDER_EFECTIVO,
                OffsetDateTime.parse("2026-03-01T00:00:00Z"), OffsetDateTime.parse("2026-03-31T23:59:59Z"),
                null, false, false, BigDecimal.ZERO, personaId, documentoId);
    }

    private CuotaDeuda cuotaSantander(Integer cuotaId, OffsetDateTime vencimiento1, BigDecimal importe1) {
        return cuotaDePersona(cuotaId, new BigDecimal("45719365"), 1, vencimiento1, importe1);
    }

    private CuotaDeuda cuotaPagada(Integer cuotaId, OffsetDateTime vencimiento1) {
        CuotaDeuda cuota = cuotaSantander(cuotaId, vencimiento1, new BigDecimal("100.00"));
        cuota.setPagado((byte) 1);
        return cuota;
    }

    private CuotaDeuda cuotaDePersona(Integer cuotaId, BigDecimal personaId, Integer documentoId,
                                      OffsetDateTime vencimiento1, BigDecimal importe1) {
        return CuotaDeuda.builder()
                .chequeraCuotaId(100L + cuotaId)
                .facultadId(6)
                .tipoChequeraId(2)
                .chequeraSerieId(123L)
                .productoId(1)
                .alternativaId(1)
                .cuotaId(cuotaId)
                .mes(3)
                .anho(2026)
                .personaNombre("Pérez, Juan")
                .personaId(personaId)
                .documentoId(documentoId)
                .vencimiento1(vencimiento1)
                .importe1(importe1)
                .build();
    }

    private SolicitudGeneracion solicitudPmc() {
        return new SolicitudGeneracion(CanalGeneracion.PMC, OffsetDateTime.parse("2026-12-01T00:00:00Z"),
                OffsetDateTime.parse("2026-12-31T23:59:59Z"), 1, false, false, null);
    }

    private CuotaDeuda cuotaPmc3592550(String codigoBarras) {
        return CuotaDeuda.builder()
                .chequeraCuotaId(77L)
                .facultadId(2)
                .tipoChequeraId(359)
                .chequeraSerieId(2550L)
                .productoId(3)
                .alternativaId(1)
                .cuotaId(10)
                .mes(12)
                .anho(2026)
                .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2027-01-31T00:00:00Z"))
                .importe1(new BigDecimal("317250.0000"))
                .importe2(new BigDecimal("326767.5000"))
                .importe3(new BigDecimal("336285.0000"))
                .codigoBarras(codigoBarras)
                .build();
    }

    private CuotaDeuda cuotaPmc59240(String codigoBarras) {
        return CuotaDeuda.builder()
                .chequeraCuotaId(77L)
                .facultadId(2)
                .tipoChequeraId(592)
                .chequeraSerieId(40L)
                .productoId(9)
                .alternativaId(1)
                .cuotaId(6)
                .mes(12)
                .anho(2026)
                .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2027-01-31T00:00:00Z"))
                .importe1(new BigDecimal("70000.0000"))
                .importe2(new BigDecimal("77000.0000"))
                .importe3(new BigDecimal("80500.0000"))
                .codigoBarras(codigoBarras)
                .build();
    }

    private DebitoPendiente debito(Long debitoId, Integer cuotaId, String cbu) {
        return DebitoPendiente.builder()
                .debitoId(debitoId)
                .facultadId(6)
                .tipoChequeraId(2)
                .chequeraSerieId(123L)
                .productoId(1)
                .alternativaId(1)
                .cuotaId(cuotaId)
                .debitoTipoId(2)
                .cbu(cbu)
                .fechaVencimiento(OffsetDateTime.parse("2026-03-31T00:00:00Z"))
                .build();
    }

}