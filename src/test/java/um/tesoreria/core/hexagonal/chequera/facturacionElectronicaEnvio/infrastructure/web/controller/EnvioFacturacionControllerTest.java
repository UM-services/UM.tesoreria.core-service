package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception.EnvioFacturacionConflictException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception.EnvioFacturacionException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception.EnvioFacturacionNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.service.EnvioFacturacionService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.ResumenEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.mapper.EnvioFacturacionDtoMapper;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebMvcTest(EnvioFacturacionController.class)
@Import(EnvioFacturacionDtoMapper.class)
class EnvioFacturacionControllerTest {

    private static final String BASE = "/api/tesoreria/core/chequera/facturacionElectronica/envio";

    @Autowired
    private MockMvcTester mockMvc;
    @MockitoBean
    private EnvioFacturacionService service;

    @Test
    void reclamaLoteYDevuelveElToken() {
        when(service.reclamar(50, 300L)).thenReturn(List.of(EnvioFacturacion.builder()
                .facturacionElectronicaId(12L)
                .estado(EstadoEnvioFacturacion.ENVIANDO)
                .intentos(1)
                .leaseToken("token-1")
                .leaseHasta(OffsetDateTime.parse("2026-12-17T08:05:00Z"))
                .prioridad(0)
                .build()));

        var response = mockMvc.post().uri(BASE + "/reclamar")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"lote\":50,\"leaseSegundos\":300}")
                .assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$[0].facturacionElectronicaId").isEqualTo(12);
        response.bodyJson().extractingPath("$[0].leaseToken").isEqualTo("token-1");
        response.bodyJson().extractingPath("$[0].intentos").isEqualTo(1);
    }

    @Test
    void reclamaConBodyVacioUsaDefaultsYValidaErrores() {
        when(service.reclamar(null, null)).thenReturn(List.of());
        mockMvc.post().uri(BASE + "/reclamar").assertThat().hasStatusOk();

        when(service.reclamar(0, 300L)).thenThrow(new EnvioFacturacionException("El lote debe estar entre 1 y 500"));
        mockMvc.post().uri(BASE + "/reclamar")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"lote\":0,\"leaseSegundos\":300}")
                .assertThat().hasStatus(400);
    }

    @Test
    void registraResultadoExitoso() {
        when(service.registrarResultado(12L, "token-1", EstadoEnvioFacturacion.ENVIADA,
                null, null, null)).thenReturn(EnvioFacturacion.builder()
                .facturacionElectronicaId(12L)
                .estado(EstadoEnvioFacturacion.ENVIADA)
                .intentos(1)
                .enviadoAt(OffsetDateTime.parse("2026-12-17T08:01:00Z"))
                .build());

        var response = mockMvc.post().uri(BASE + "/12/resultado")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"leaseToken\":\"token-1\",\"estado\":\"ENVIADA\"}")
                .assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$.estado").isEqualTo("ENVIADA");
        response.bodyJson().extractingPath("$.enviadoAt").isEqualTo("2026-12-17T08:01:00Z");
    }

    @Test
    void registraResultadoTransitorioConProximoIntentoYErroresHttp() {
        var proximo = OffsetDateTime.parse("2026-12-17T08:06:00Z");
        when(service.registrarResultado(12L, "token-1", EstadoEnvioFacturacion.ERROR_TRANSITORIO,
                "SMTP_ERROR", "timeout", proximo)).thenReturn(EnvioFacturacion.builder()
                .facturacionElectronicaId(12L)
                .estado(EstadoEnvioFacturacion.ERROR_TRANSITORIO)
                .intentos(1)
                .errorCodigo("SMTP_ERROR")
                .errorMensaje("timeout")
                .proximoIntento(proximo)
                .build());

        var response = mockMvc.post().uri(BASE + "/12/resultado")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"leaseToken":"token-1","estado":"ERROR_TRANSITORIO","errorCodigo":"SMTP_ERROR",
                         "errorMensaje":"timeout","proximoIntento":"2026-12-17T08:06:00Z"}
                        """)
                .assertThat().hasStatusOk();
        response.bodyJson().extractingPath("$.proximoIntento").isEqualTo("2026-12-17T08:06:00Z");

        when(service.registrarResultado(eq(13L), any(), any(), any(), any(), any()))
                .thenThrow(new EnvioFacturacionConflictException("lease perdido"));
        mockMvc.post().uri(BASE + "/13/resultado")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"leaseToken\":\"x\",\"estado\":\"ENVIADA\"}")
                .assertThat().hasStatus(409);

        mockMvc.post().uri(BASE + "/13/resultado")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"leaseToken\":\"x\",\"estado\":\"DESCONOCIDO\"}")
                .assertThat().hasStatus(400);
    }

    @Test
    void reenviaConPermisoYManejaConflictos() {
        when(service.reenviar(5L, 12L)).thenReturn(EnvioFacturacion.builder()
                .facturacionElectronicaId(12L)
                .estado(EstadoEnvioFacturacion.PENDIENTE)
                .prioridad(1)
                .build());

        var response = mockMvc.post().uri(BASE + "/12/reenviar")
                .header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$.mensaje").isEqualTo("Reenvío encolado");
        response.bodyJson().extractingPath("$.envio.prioridad").isEqualTo(1);

        when(service.reenviar(5L, 99L))
                .thenThrow(new EnvioFacturacionNotFoundException("No existe"));
        mockMvc.post().uri(BASE + "/99/reenviar").header("X-User-Id", "5")
                .assertThat().hasStatus(404);

        when(service.reenviar(5L, 13L))
                .thenThrow(new EnvioFacturacionConflictException("se está enviando"));
        mockMvc.post().uri(BASE + "/13/reenviar").header("X-User-Id", "5")
                .assertThat().hasStatus(409);
    }

    @Test
    void resumeEnvios() {
        when(service.resumen(5L)).thenReturn(ResumenEnvioFacturacion.builder()
                .total(3)
                .pendientes(1)
                .enviando(0)
                .enviadas(1)
                .errorTransitorio(0)
                .errorDefinitivo(1)
                .prioritarios(0)
                .pendienteMasAntiguo(EnvioFacturacion.builder()
                        .facturacionElectronicaId(12L)
                        .estado(EstadoEnvioFacturacion.PENDIENTE)
                        .intentos(0)
                        .build())
                .ultimosErrores(List.of(EnvioFacturacion.builder()
                        .facturacionElectronicaId(13L)
                        .estado(EstadoEnvioFacturacion.ERROR_DEFINITIVO)
                        .intentos(1)
                        .errorCodigo("SIN_EMAIL")
                        .errorMensaje("Sin e-mails para ENVIAR")
                        .build()))
                .build());

        var response = mockMvc.get().uri(BASE + "/resumen")
                .header("X-User-Id", "5")
                .assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$.total").isEqualTo(3);
        response.bodyJson().extractingPath("$.pendienteMasAntiguo.facturacionElectronicaId").isEqualTo(12);
        response.bodyJson().extractingPath("$.ultimosErrores[0].errorCodigo").isEqualTo("SIN_EMAIL");
    }

    @Test
    void declaraLosPermisosPorEndpoint() {
        Map<String, String> permisos = Arrays.stream(EnvioFacturacionController.class.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(RequierePermiso.class))
                .collect(Collectors.toMap(method -> method.getName(),
                        method -> method.getAnnotation(RequierePermiso.class).value()));
        assertThat(permisos)
                .containsEntry("reclamar", "chequeras.facturacionElectronica.administrar")
                .containsEntry("registrarResultado", "chequeras.facturacionElectronica.administrar")
                .containsEntry("reenviar", "chequeras.facturacionElectronica.enviar")
                .containsEntry("resumen", "chequeras.facturacionElectronica.consultar")
                .hasSize(4);
    }
}
