package um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.application.service.ArancelTipoService;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoLectivoByLectivoIdUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.model.ArancelTipo;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.mapper.ArancelTipoDtoMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(ArancelTipoController.class)
@Import(ArancelTipoDtoMapper.class)
class ArancelTipoControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ArancelTipoService service;

    @MockitoBean
    private GetArancelTipoLectivoByLectivoIdUseCase getArancelTipoLectivoByLectivoIdUseCase;

    @Test
    void conservaElJsonConLosCamposDeAuditoria() throws Exception {
        var entity = ArancelTipo.builder()
                .arancelTipoId(1).descripcion("Ciclo Completo").medioArancel((byte) 0).habilitado((byte) 1)
                .updated(LocalDateTime.of(2026, 3, 2, 17, 18, 33)).build();
        when(service.findByArancelTipoId(1)).thenReturn(entity);

        var response = mockMvc.get().uri("/aranceltipo/1").assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$.arancelTipoId").isEqualTo(1);
        response.bodyJson().extractingPath("$.descripcion").isEqualTo("Ciclo Completo");
        response.bodyJson().extractingPath("$.created").isEmpty();
        response.bodyJson().extractingPath("$.updated").isEqualTo("2026-03-02T17:18:33");
    }

    @Test
    void aceptaElRequestLegacyYDevuelveLaRespuestaMapeada() throws Exception {
        var entity = ArancelTipo.builder()
                .arancelTipoId(2).descripcion("Cursa Parcial").medioArancel((byte) 0).habilitado((byte) 1).build();
        when(service.add(any())).thenReturn(entity);

        var response = mockMvc.post().uri("/api/tesoreria/core/aranceltipo/")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"arancelTipoId\":2,\"descripcion\":\"Cursa Parcial\",\"medioArancel\":0,\"habilitado\":1}")
                .exchange();

        org.assertj.core.api.Assertions.assertThat(response).hasStatusOk();
        org.assertj.core.api.Assertions.assertThat(response.getResponse().getContentAsString())
                .contains("\"arancelTipoId\":2").contains("\"descripcion\":\"Cursa Parcial\"");
    }

    @Test
    void listaLosHabilitadosConRespuestaDelSlice() {
        var entity = ArancelTipo.builder().arancelTipoId(1).descripcion("Ciclo Completo").build();
        when(service.findAllHabilitados()).thenReturn(List.of(entity));

        var response = mockMvc.get().uri("/aranceltipo/habilitados").assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$[0].arancelTipoId").isEqualTo(1);
    }
}
