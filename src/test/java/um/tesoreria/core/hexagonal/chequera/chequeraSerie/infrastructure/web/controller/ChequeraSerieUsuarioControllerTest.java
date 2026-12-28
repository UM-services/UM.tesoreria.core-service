package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieResumenService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequerasPorUsuarioAsignadasService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequerasPorUsuarioService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.FacultadSedeChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto.FacultadSedeChequeraResponse;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.mapper.ChequeraSerieDtoMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(ChequeraSerieController.class)
class ChequeraSerieUsuarioControllerTest {

    @Autowired
    private MockMvcTester mockMvc;
    @MockitoBean
    private ChequeraSerieService chequeraSerieService;
    @MockitoBean
    private ChequeraCuotaService chequeraCuotaService;
    @MockitoBean
    private ChequeraSerieDtoMapper chequeraSerieDtoMapper;
    @MockitoBean
    private ChequerasPorUsuarioService chequerasPorUsuarioService;
    @MockitoBean
    private ChequerasPorUsuarioAsignadasService chequerasPorUsuarioAsignadasService;
    @MockitoBean
    private ChequeraSerieResumenService chequeraSerieResumenService;

    @Test
    void exposesPaginatedDebtStatusForAssignedUser() {
        var chequera = ChequeraSerie.builder()
                .chequeraId(10L)
                .facultadId(2)
                .lectivoId(2026)
                .becaPorcentaje(new BigDecimal("0.5"))
                .hpum((byte) 1)
                .importeDeuda(new BigDecimal("120.50"))
                .cuotasDeuda(2)
                .build();
        when(chequerasPorUsuarioService.findAll(7L, 2026, null, null, 0, 20))
                .thenReturn(new PageImpl<>(List.of(chequera), PageRequest.of(0, 20), 1));

        var response = mockMvc.get().uri("/api/tesoreria/core/chequeraSerie/usuario/7/lectivo/2026")
                .accept(MediaType.APPLICATION_JSON)
                .assertThat()
                .hasStatusOk();
        response.bodyJson().extractingPath("$.content[0].estadoDeuda").isEqualTo("CON_DEUDA_VENCIDA");
        response.bodyJson().extractingPath("$.content[0].becaPorcentaje").isEqualTo(0.5);
        response.bodyJson().extractingPath("$.content[0].hpum").isEqualTo(true);
        response.bodyJson().extractingPath("$.totalElements").isEqualTo(1);
        response.bodyJson().extractingPath("$.number").isEqualTo(0);
        response.bodyJson().extractingPath("$.size").isEqualTo(20);
        response.bodyJson().extractingPath("$.totalPages").isEqualTo(1);
    }

    @Test
    void resumenLectivoDevuelveLaRespuestaDelSlice() {
        var item = new FacultadSedeChequera(1, "Facultad de Ingeniería", 2, "San Rafael", 10L);
        when(chequeraSerieService.resumenLectivo(37)).thenReturn(List.of(item));
        when(chequeraSerieDtoMapper.toResumenLectivoResponse(any()))
                .thenReturn(new FacultadSedeChequeraResponse(1, "Facultad de Ingeniería", 2, "San Rafael", 10L));

        var response = mockMvc.get().uri("/api/tesoreria/core/chequeraSerie/resumen/lectivo/37")
                .assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$[0].facultad").isEqualTo("Facultad de Ingeniería");
        response.bodyJson().extractingPath("$[0].geografica").isEqualTo("San Rafael");
        response.bodyJson().extractingPath("$[0].cantidad").isEqualTo(10);
    }

    @Test
    void rejectsPartialStudentFilter() {
        when(chequerasPorUsuarioService.findAll(7L, 2026, new BigDecimal("123"), null, 0, 20))
                .thenThrow(new ChequerasPorUsuarioService.InvalidQueryException());

        mockMvc.get().uri("/api/tesoreria/core/chequeraSerie/usuario/7/lectivo/2026?personaId=123")
                .assertThat()
                .hasStatus(400);
    }

    @Test
    void asignacionesEndpointUsesTheThreeDimensionService() {
        var chequera = ChequeraSerie.builder()
                .chequeraId(11L)
                .facultadId(2)
                .geograficaId(1)
                .lectivoId(2026)
                .importeDeuda(BigDecimal.ZERO)
                .cuotasDeuda(0)
                .build();
        when(chequerasPorUsuarioAsignadasService.findAll(7L, 2026, null, null, 0, 20))
                .thenReturn(new PageImpl<>(List.of(chequera), PageRequest.of(0, 20), 1));

        var response = mockMvc.get()
                .uri("/api/tesoreria/core/chequeraSerie/usuario/7/lectivo/2026/asignaciones")
                .accept(MediaType.APPLICATION_JSON)
                .assertThat()
                .hasStatusOk();
        response.bodyJson().extractingPath("$.content[0].estadoDeuda").isEqualTo("SIN_DEUDA_VENCIDA");
        response.bodyJson().extractingPath("$.content[0].hpum").isEqualTo(false);
        response.bodyJson().extractingPath("$.totalElements").isEqualTo(1);
    }

    @Test
    void asignacionesEndpointRejectsOversizedPage() {
        when(chequerasPorUsuarioAsignadasService.findAll(7L, 2026, null, null, 0, 101))
                .thenThrow(new ChequerasPorUsuarioAsignadasService.InvalidQueryException());

        mockMvc.get().uri("/api/tesoreria/core/chequeraSerie/usuario/7/lectivo/2026/asignaciones?size=101")
                .assertThat()
                .hasStatus(400);
    }
}
