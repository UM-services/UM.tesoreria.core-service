package um.tesoreria.core.hexagonal.sistema.tool.infrastructure.web.controller;

import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import um.tesoreria.core.hexagonal.sistema.tool.application.service.ToolService;
import um.tesoreria.core.hexagonal.sistema.tool.domain.ports.in.ToolUseCase;

@WebMvcTest(ToolController.class)
class ToolControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ToolUseCase service;

    @Test
    void mailValidateConservaLaRutaYElResultado() {
        when(service.mailValidate("alumno@um.edu.ar")).thenReturn(true);

        for (String ruta : new String[] {"/tool/mailvalidate", "/api/tesoreria/core/tool/mailvalidate"}) {
            mockMvc.post().uri(ruta).contentType(MediaType.APPLICATION_JSON)
                    .content("[\"alumno@um.edu.ar\"]")
                    .assertThat().hasStatusOk().bodyJson().extractingPath("$").isEqualTo(true);
        }
    }

    @Test
    void toolServiceRechazaArrobasInvalidasYEnie() {
        ToolService real = new ToolService();
        org.assertj.core.api.Assertions.assertThat(real.mailValidate("alumno@um.edu.ar")).isTrue();
        org.assertj.core.api.Assertions.assertThat(real.mailValidate("sin-arroba")).isFalse();
        org.assertj.core.api.Assertions.assertThat(real.mailValidate("año@um.edu.ar")).isFalse();
    }

}
