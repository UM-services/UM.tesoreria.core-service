package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.FacturacionElectronicaAutomaticaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.TrabajoFacturacionNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service.FacturacionElectronicaAutomaticaService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PaginaTrabajosFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ResultadoProcesamiento;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ResumenFacturacionAutomatica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.TrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.mapper.FacturacionElectronicaAutomaticaDtoMapper;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@WebMvcTest(FacturacionElectronicaAutomaticaController.class)
@Import(FacturacionElectronicaAutomaticaDtoMapper.class)
class FacturacionElectronicaAutomaticaControllerTest {

    private static final String BASE = "/api/tesoreria/core/chequera/facturacionElectronica/automatica";

    @Autowired MockMvcTester mockMvc;
    @MockitoBean FacturacionElectronicaAutomaticaService service;

    @Test
    void devuelveElEstado() {
        when(service.resumen()).thenReturn(ResumenFacturacionAutomatica.builder()
                .total(10).pendientes(3).enProceso(1).emitidas(4)
                .errorTransitorio(1).rechazadas(1).requiereRevision(0)
                .ultimoEmitido(OffsetDateTime.parse("2026-12-15T02:00:00Z")).build());

        var response = mockMvc.get().uri(BASE + "/estado")
                .header("X-User-Id", "5")
                .assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$.total").isEqualTo(10);
        response.bodyJson().extractingPath("$.pendientes").isEqualTo(3);
        response.bodyJson().extractingPath("$.emitidas").isEqualTo(4);
        response.bodyJson().extractingPath("$.ultimoEmitido").asString().contains("2026-12-15T02:00:00Z");
    }

    @Test
    void listaTrabajosConFiltroPorBody() {
        when(service.listar(EstadoTrabajoFacturacion.PENDIENTE, 0, 20))
                .thenReturn(PaginaTrabajosFacturacion.builder()
                        .trabajos(List.of(TrabajoFacturacion.builder()
                                .trabajoId(1L).chequeraPagoId(10L)
                                .estado(EstadoTrabajoFacturacion.PENDIENTE).intentos(0).build()))
                        .page(0).size(20).totalElements(1).totalPages(1).build());

        var response = mockMvc.post().uri(BASE + "/trabajos")
                .header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"estado\":\"PENDIENTE\",\"page\":0,\"size\":20}")
                .assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$.totalElements").isEqualTo(1);
        response.bodyJson().extractingPath("$.trabajos[0].chequeraPagoId").isEqualTo(10);
        response.bodyJson().extractingPath("$.trabajos[0].estado").isEqualTo("PENDIENTE");
    }

    @Test
    void procesaAhoraPasaElLimiteYDevuelveContadores() {
        when(service.procesarAhora(5)).thenReturn(ResultadoProcesamiento.builder()
                .procesados(5).emitidas(3).transitorias(1).rechazadas(1).build());

        var response = mockMvc.post().uri(BASE + "/procesar")
                .header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"limite\":5}")
                .assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$.procesados").isEqualTo(5);
        response.bodyJson().extractingPath("$.emitidas").isEqualTo(3);
    }

    @Test
    void reintentarYReconciliarMapeanEstadosYErrores() {
        TrabajoFacturacion trabajo = TrabajoFacturacion.builder()
                .trabajoId(1L).chequeraPagoId(10L)
                .estado(EstadoTrabajoFacturacion.PENDIENTE).intentos(0).build();
        when(service.reintentar(1L, 5L)).thenReturn(trabajo);
        when(service.reconciliar(2L, 5L)).thenReturn(TrabajoFacturacion.builder()
                .trabajoId(2L).chequeraPagoId(11L)
                .estado(EstadoTrabajoFacturacion.REQUIERE_REVISION)
                .ultimoErrorCodigo("RECONCILIACION_NO_ENCONTRADO").build());

        mockMvc.post().uri(BASE + "/trabajo/1/reintentar")
                .header("X-User-Id", "5")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.estado").isEqualTo("PENDIENTE");

        var reconciliado = mockMvc.post().uri(BASE + "/trabajo/2/reconciliar")
                .header("X-User-Id", "5")
                .assertThat().hasStatusOk();
        reconciliado.bodyJson().extractingPath("$.estado").isEqualTo("REQUIERE_REVISION");
        reconciliado.bodyJson().extractingPath("$.ultimoErrorCodigo").isEqualTo("RECONCILIACION_NO_ENCONTRADO");

        doThrow(new TrabajoFacturacionNotFoundException("No existe"))
                .when(service).reintentar(99L, 5L);
        mockMvc.post().uri(BASE + "/trabajo/99/reintentar")
                .header("X-User-Id", "5")
                .assertThat().hasStatus(404);

        doThrow(new FacturacionElectronicaAutomaticaException("No se puede"))
                .when(service).reconciliar(3L, 5L);
        mockMvc.post().uri(BASE + "/trabajo/3/reconciliar")
                .header("X-User-Id", "5")
                .assertThat().hasStatus(400);
    }

    @Test
    void backfillEncolaYValidaRango() {
        when(service.backfill(any(), any(), eq(100))).thenReturn(12);
        var response = mockMvc.post().uri(BASE + "/backfill")
                .header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fechaDesde\":\"2026-12-01\",\"fechaHasta\":\"2026-12-15\",\"limite\":100}")
                .assertThat().hasStatusOk();
        response.bodyJson().extractingPath("$.encolados").isEqualTo(12);

        when(service.backfill(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("fechaHasta debe ser posterior o igual a fechaDesde"));
        mockMvc.post().uri(BASE + "/backfill")
                .header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fechaDesde\":\"2026-12-15\",\"fechaHasta\":\"2026-12-01\"}")
                .assertThat().hasStatus(400);
    }
}
