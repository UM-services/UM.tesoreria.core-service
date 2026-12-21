package um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import um.tesoreria.core.hexagonal.personas.personaSuspendido.application.exception.PersonaSuspendidoException;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.model.PersonaSuspendido;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.ports.in.PersonaSuspendidoUseCase;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.web.mapper.PersonaSuspendidoDtoMapper;

@WebMvcTest(PersonaSuspendidoController.class)
@Import(PersonaSuspendidoDtoMapper.class)
class PersonaSuspendidoControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private PersonaSuspendidoUseCase service;

    private static final String BASE = "/api/tesoreria/core/personaSuspendido";
    private static final PersonaSuspendido SUSPENDIDO =
            new PersonaSuspendido(7L, new BigDecimal("10"), 2, 1, 3, (byte) 0);

    @Test
    void listadoPorSedeYBusquedasRespondenElJson() {
        when(service.findAllBySede(1, 3)).thenReturn(List.of(SUSPENDIDO));
        when(service.findByPersonaSuspendidoId(7L)).thenReturn(SUSPENDIDO);
        when(service.findByUnique(new BigDecimal("10"), 2)).thenReturn(SUSPENDIDO);

        for (String ruta : List.of(BASE + "/sede/1/3", "/personaSuspendido/sede/1/3")) {
            mockMvc.get().uri(ruta).assertThat().hasStatusOk()
                    .bodyJson().extractingPath("$[0].facultadId").isEqualTo(1);
        }
        mockMvc.get().uri(BASE + "/7").assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.documentoId").isEqualTo(2);
        mockMvc.get().uri(BASE + "/unique/10/2").assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.geograficaId").isEqualTo(3);
    }

    @Test
    void busquedasInexistentesResponden400() {
        when(service.findByPersonaSuspendidoId(7L)).thenThrow(new PersonaSuspendidoException(7L));
        when(service.findByUnique(new BigDecimal("10"), 2))
                .thenThrow(new PersonaSuspendidoException(new BigDecimal("10"), 2));

        mockMvc.get().uri(BASE + "/7").assertThat().hasStatus(400);
        mockMvc.get().uri(BASE + "/unique/10/2").assertThat().hasStatus(400);
    }

    @Test
    void postYDeleteConservanContrato() {
        when(service.add(any())).thenReturn(SUSPENDIDO);
        String cuerpo = """
                {"personaId":10,"documentoId":2,"facultadId":1,"geograficaId":3,"notificado":0}""";

        mockMvc.post().uri(BASE + "/").contentType(MediaType.APPLICATION_JSON).content(cuerpo)
                .assertThat().hasStatusOk().bodyJson().extractingPath("$.personaSuspendidoId").isEqualTo(7);
        mockMvc.delete().uri(BASE + "/7").assertThat().hasStatus(204);
        verify(service).delete(7L);
    }

}
