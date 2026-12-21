package um.tesoreria.core.hexagonal.personas.postal.infrastructure.web.controller;

import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import um.tesoreria.core.hexagonal.personas.postal.domain.model.Postal;
import um.tesoreria.core.hexagonal.personas.postal.domain.ports.in.PostalUseCase;
import um.tesoreria.core.hexagonal.personas.postal.infrastructure.web.mapper.PostalDtoMapper;

@WebMvcTest(PostalController.class)
@Import(PostalDtoMapper.class)
class PostalControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private PostalUseCase service;

    @Test
    void getDevuelveElPostalPorRutaCortaYLarga() {
        when(service.findByCodigopostal(5500)).thenReturn(Postal.builder().codigopostal(5500)
                .distrito("Mendoza").localidad("Mendoza").provincia("Mendoza").build());

        for (String ruta : new String[] {"/postal/5500", "/api/tesoreria/core/postal/5500"}) {
            mockMvc.get().uri(ruta).assertThat().hasStatusOk()
                    .bodyJson().extractingPath("$.localidad").isEqualTo("Mendoza");
        }
    }

}
