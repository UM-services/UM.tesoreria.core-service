package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.exception.CodigosBarrasInconsistentesException;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CanalGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CuotaReferencia;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.InconsistenciaGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.PreviewGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.ResultadoGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.ResultadoOperacionDebito;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.SolicitudGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.TipoPublicacionSantander;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.in.AnularEnvioDebitoUseCase;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.in.ConsultarInconsistenciasGeneracionUseCase;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.in.GenerarArchivoUseCase;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.in.PreviewGeneracionUseCase;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.in.ReprogramarVencimientoDebitoUseCase;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.web.mapper.GeneracionArchivoDtoMapper;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(GeneracionArchivoController.class)
@Import(GeneracionArchivoDtoMapper.class)
class GeneracionArchivoControllerTest {

    private static final String BASE = "/api/tesoreria/core/cobranza/generacion";

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private PreviewGeneracionUseCase previewGeneracionUseCase;
    @MockitoBean
    private GenerarArchivoUseCase generarArchivoUseCase;
    @MockitoBean
    private AnularEnvioDebitoUseCase anularEnvioDebitoUseCase;
    @MockitoBean
    private ReprogramarVencimientoDebitoUseCase reprogramarVencimientoDebitoUseCase;
    @MockitoBean
    private ConsultarInconsistenciasGeneracionUseCase consultarInconsistenciasGeneracionUseCase;

    @Test
    void canalesDevuelveLosSieteCanales() {
        var respuesta = mockMvc.get().uri(BASE + "/canal").exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.length()").isEqualTo(7);
        assertThat(respuesta).bodyJson().extractingPath("$[6].codigo").isEqualTo("SANTANDER_EFECTIVO");
        assertThat(respuesta).bodyJson().extractingPath("$[6].slug").isEqualTo("santander-efectivo");
        assertThat(respuesta).bodyJson().extractingPath("$[6].nombre").isEqualTo("Santander Efectivo");
    }

    @Test
    void previewConvierteLasFechasDelBody() {
        when(previewGeneracionUseCase.preview(any())).thenReturn(new PreviewGeneracion(
                CanalGeneracion.PMC, 1, new BigDecimal("123.45"), 0, List.of(), List.of()));

        var respuesta = mockMvc.post().uri(BASE + "/pmc/preview")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"desde\":\"2026-03-01\",\"hasta\":\"2026-03-31\"}")
                .exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.registros").isEqualTo(1);
        assertThat(respuesta).bodyJson().extractingPath("$.canal").isEqualTo("PMC");
    }

    @Test
    void generarDevuelveElArchivoConSuNombreYContentType() throws Exception {
        byte[] contenido = "abc".getBytes(StandardCharsets.UTF_8);
        when(generarArchivoUseCase.generar(any())).thenReturn(new ResultadoGeneracion(
                "PMC_20260315.txt", "text/plain", contenido, 1, new BigDecimal("123.45")));

        var respuesta = mockMvc.post().uri(BASE + "/pmc")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"desde\":\"2026-03-01\",\"hasta\":\"2026-03-31\"}")
                .exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta.getResponse().getHeader("Content-Disposition"))
                .contains("PMC_20260315.txt");
        assertThat(respuesta.getResponse().getContentType()).contains("text/plain");
        assertThat(respuesta.getResponse().getContentAsString()).isEqualTo("abc");
    }

    @Test
    void generarSantanderEfectivoDevuelveLaPlanillaXlsx() throws Exception {
        when(generarArchivoUseCase.generar(any())).thenReturn(new ResultadoGeneracion(
                "SantanderEfectivo_20260315.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new byte[]{1, 2, 3}, 1, new BigDecimal("123.45")));

        var respuesta = mockMvc.post().uri(BASE + "/santander-efectivo")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"desde\":\"2026-03-01\",\"hasta\":\"2026-03-31\"}")
                .exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta.getResponse().getHeader("Content-Disposition"))
                .contains("SantanderEfectivo_20260315.xlsx");
        assertThat(respuesta.getResponse().getContentType()).contains("spreadsheetml");
        ArgumentCaptor<SolicitudGeneracion> solicitud = ArgumentCaptor.forClass(SolicitudGeneracion.class);
        verify(generarArchivoUseCase).generar(solicitud.capture());
        assertThat(solicitud.getValue().canal()).isEqualTo(CanalGeneracion.SANTANDER_EFECTIVO);
        assertThat(solicitud.getValue().personaId()).isNull();
        assertThat(solicitud.getValue().documentoId()).isNull();
        assertThat(solicitud.getValue().tipoPublicacion()).isEqualTo(TipoPublicacionSantander.ONLINE);
    }

    @Test
    void generarSantanderEfectivoPasaElTipoDePublicacionElegido() {
        when(generarArchivoUseCase.generar(any())).thenReturn(new ResultadoGeneracion(
                "SantanderEfectivo_20260315.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new byte[]{1}, 1, new BigDecimal("1.00")));

        var respuesta = mockMvc.post().uri(BASE + "/santander-efectivo")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"desde\":\"2026-03-01\",\"hasta\":\"2026-03-31\",\"tipoPublicacion\":\"BATCH\"}")
                .exchange();

        assertThat(respuesta).hasStatusOk();
        ArgumentCaptor<SolicitudGeneracion> solicitud = ArgumentCaptor.forClass(SolicitudGeneracion.class);
        verify(generarArchivoUseCase).generar(solicitud.capture());
        assertThat(solicitud.getValue().tipoPublicacion()).isEqualTo(TipoPublicacionSantander.BATCH);
    }

    @Test
    void unTipoDePublicacionInvalidoSeRechazaConBadRequest() {
        var respuesta = mockMvc.post().uri(BASE + "/santander-efectivo")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"desde\":\"2026-03-01\",\"hasta\":\"2026-03-31\",\"tipoPublicacion\":\"OTRO\"}")
                .exchange();

        assertThat(respuesta).hasStatus(HttpStatus.BAD_REQUEST);
        verify(generarArchivoUseCase, never()).generar(any());
    }

    @Test
    void previewDeSantanderEfectivoPasaElFiltroDePersona() {
        when(previewGeneracionUseCase.preview(any())).thenReturn(new PreviewGeneracion(
                CanalGeneracion.SANTANDER_EFECTIVO, 1, new BigDecimal("123.45"), 0, List.of(), List.of()));

        var respuesta = mockMvc.post().uri(BASE + "/santander-efectivo/preview")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"desde\":\"2026-03-01\",\"hasta\":\"2026-03-31\","
                        + "\"personaId\":45719365,\"documentoId\":1}")
                .exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.canal").isEqualTo("SANTANDER_EFECTIVO");
        ArgumentCaptor<SolicitudGeneracion> solicitud = ArgumentCaptor.forClass(SolicitudGeneracion.class);
        verify(previewGeneracionUseCase).preview(solicitud.capture());
        assertThat(solicitud.getValue().personaId()).isEqualByComparingTo("45719365");
        assertThat(solicitud.getValue().documentoId()).isEqualTo(1);
    }

    @Test
    void unFiltroDePersonaIncompletoSeRechazaConBadRequest() {
        when(previewGeneracionUseCase.preview(any()))
                .thenThrow(new IllegalArgumentException("falta el tipo de documento"));

        var respuesta = mockMvc.post().uri(BASE + "/santander-efectivo/preview")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"desde\":\"2026-03-01\",\"hasta\":\"2026-03-31\",\"personaId\":45719365}")
                .exchange();

        assertThat(respuesta).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void generarExponeElMotivoCuandoSeBloquea() {
        when(generarArchivoUseCase.generar(any()))
                .thenThrow(new IllegalStateException("No se puede generar: código de barras inconsistente"));

        var respuesta = mockMvc.post().uri(BASE + "/pmc")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"desde\":\"2026-03-01\",\"hasta\":\"2026-03-31\"}")
                .exchange();

        assertThat(respuesta).hasStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(respuesta).bodyJson().extractingPath("$.message").asString()
                .contains("código de barras inconsistente");
    }

    @Test
    void generarExponeLasBoletasConDatosDelDuenioCuandoSeBloquea() {
        CuotaReferencia referencia = new CuotaReferencia(null, 1, "Ingeniería", 2, "Pregrado",
                14160L, "Centro", "2026", new BigDecimal("45719365"), 1, "Pérez, Juan",
                1, "Matrícula", 1, 2, 11, 2026,
                java.time.OffsetDateTime.parse("2026-12-26T00:00:00Z"), new BigDecimal("193000.00"),
                "2550100214160211260201930001911202605790011057900310");
        when(generarArchivoUseCase.generar(any())).thenThrow(new CodigosBarrasInconsistentesException(
                "No se puede generar el archivo: 1 boleta(s) con código de barras inconsistente.",
                List.of(InconsistenciaGeneracion.barcode(555L,
                        "código de barras inconsistente: fecha del 1er vencimiento", referencia))));

        var respuesta = mockMvc.post().uri(BASE + "/pmc")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"desde\":\"2026-12-01\",\"hasta\":\"2026-12-31\"}")
                .exchange();

        assertThat(respuesta).hasStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(respuesta).bodyJson().extractingPath("$.total").isEqualTo(1);
        assertThat(respuesta).bodyJson().extractingPath("$.truncado").isEqualTo(false);
        assertThat(respuesta).bodyJson().extractingPath("$.inconsistencias[0].severidad")
                .isEqualTo("BLOQUEANTE");
        assertThat(respuesta).bodyJson().extractingPath("$.inconsistencias[0].causa")
                .isEqualTo("CODIGO_BARRAS");
        assertThat(respuesta).bodyJson().extractingPath("$.inconsistencias[0].referencia.personaNombre")
                .isEqualTo("Pérez, Juan");
        assertThat(respuesta).bodyJson().extractingPath("$.inconsistencias[0].referencia.chequeraSerieId")
                .isEqualTo(14160);
    }

    @Test
    void inconsistenciasDelPeriodoDevuelvenElModeloEnriquecido() {
        when(consultarInconsistenciasGeneracionUseCase.inconsistencias(any(), any()))
                .thenReturn(List.of(InconsistenciaGeneracion.barcode(555L,
                        "código de barras vacío", null)));

        var respuesta = mockMvc.get()
                .uri(BASE + "/inconsistencias/2026-12-01T00:00:00Z/2026-12-31T23:59:59Z")
                .exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$[0].chequeraCuotaId").isEqualTo(555);
        assertThat(respuesta).bodyJson().extractingPath("$[0].severidad").isEqualTo("BLOQUEANTE");
    }

    @Test
    void anulacionDeDebitoDirectoDevuelveElConteo() {
        when(anularEnvioDebitoUseCase.anular(any()))
                .thenReturn(new ResultadoOperacionDebito("ANULACION", 1, 0));

        var respuesta = mockMvc.post().uri(BASE + "/debito-directo/anulacion")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fechaEnvio\":\"2026-03-15\"}")
                .exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.registros").isEqualTo(1);
        verify(anularEnvioDebitoUseCase).anular(any());
    }

    @Test
    void reprogramacionDevuelveElConteo() {
        when(reprogramarVencimientoDebitoUseCase.reprogramar(any()))
                .thenReturn(new ResultadoOperacionDebito("REPROGRAMACION", 2, 1));

        var respuesta = mockMvc.post().uri(BASE + "/debito-directo/reprogramacion")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"desde\":\"2026-03-01\",\"hasta\":\"2026-03-31\","
                        + "\"fechaVencimiento\":\"2026-04-01\"}")
                .exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.registros").isEqualTo(2);
        assertThat(respuesta).bodyJson().extractingPath("$.omitidos").isEqualTo(1);
    }

}