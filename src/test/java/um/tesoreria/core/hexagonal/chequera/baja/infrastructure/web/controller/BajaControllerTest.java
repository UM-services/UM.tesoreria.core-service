package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.chequera.baja.application.service.BajaService;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.Baja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.AnularBajaUseCase;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.BajaJsonUseCase;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.mapper.BajaDtoMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(BajaController.class)
@Import(BajaDtoMapper.class)
class BajaControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private BajaService service;

    @MockitoBean
    private AnularBajaUseCase anularBajaUseCase;

    @MockitoBean
    private BajaJsonUseCase bajaJsonUseCase;

    @Test
    void conservaElJsonDeLaBajaYSuFecha() throws Exception {
        var baja = Baja.builder()
                .bajaId(2L).facultadId(1).tipoChequeraId(1).chequeraSerieId(236L).chequeraId(131L)
                .lectivoId(14).personaId(new BigDecimal("31432494")).documentoId(1)
                .fecha(OffsetDateTime.parse("2003-08-25T00:00:00Z"))
                .observaciones("").egresado((byte) 0).build();
        when(service.findByUnique(1, 1, 236L)).thenReturn(baja);
        when(bajaJsonUseCase.findByUniqueJson(1, 1, 236L)).thenReturn(Map.of(
                "bajaId", 2, "fecha", "2003-08-25T00:00:00Z", "facultad", "placeholder"));

        var response = mockMvc.get().uri("/api/tesoreria/core/baja/unique/1/1/236").assertThat().hasStatusOk();

        response.bodyJson().extractingPath("$.bajaId").isEqualTo(2);
        response.bodyJson().extractingPath("$.fecha").isEqualTo("2003-08-25T00:00:00Z");
    }

    @Test
    void mapeaElRequestDeAltaALaEntidadYDevuelveElJsonLegacy() throws Exception {
        var saved = Baja.builder()
                .bajaId(9L).facultadId(1).tipoChequeraId(2).chequeraSerieId(30L)
                .personaId(new BigDecimal("100")).documentoId(1).egresado((byte) 1).build();
        when(service.add(any())).thenReturn(saved);
        when(bajaJsonUseCase.toJson(saved)).thenReturn(Map.of("bajaId", 9, "egresado", 1));

        var response = mockMvc.post().uri("/baja/")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"facultadId\":1,\"tipoChequeraId\":2,\"chequeraSerieId\":30,\"personaId\":100,\"documentoId\":1,\"egresado\":1}")
                .exchange();

        org.assertj.core.api.Assertions.assertThat(response).hasStatusOk();
        org.assertj.core.api.Assertions.assertThat(response.getResponse().getContentAsString())
                .contains("\"bajaId\":9").contains("\"egresado\":1");
    }
}
