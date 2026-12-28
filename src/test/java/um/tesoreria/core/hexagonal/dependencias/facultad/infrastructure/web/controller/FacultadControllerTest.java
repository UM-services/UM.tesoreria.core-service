package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.dependencias.facultad.application.service.FacultadService;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivo;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivoSede;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadPersona;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.web.mapper.FacultadDtoMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(FacultadController.class)
@Import(FacultadDtoMapper.class)
class FacultadControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private FacultadService service;

    @Test
    void preservaJsonDeLasVistasLegacy() {
        when(service.findAllByLectivoId(2)).thenReturn(List.of(FacultadLectivo.builder()
                .unified("1.2").facultadId(1).nombre("Ingeniería").lectivoId(2).build()));
        when(service.findAllByPersona(new BigDecimal("123"), 1, 2)).thenReturn(List.of(FacultadPersona.builder()
                .chequeraId(7L).facultadId(1).personaId(new BigDecimal("123")).documentoId(1).lectivoId(2).build()));
        when(service.findAllByDisenho(2, 0)).thenReturn(List.of(FacultadLectivoSede.builder()
                .facultadId(1).lectivoId(2).geograficaId(3).nombre("Ingeniería").build()));

        mockMvc.get().uri("/facultad/lectivo/2")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].nombre").isEqualTo("Ingeniería");
        mockMvc.get().uri("/facultad/bypersona/123/1/2")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].chequeraId").isEqualTo(7);
        mockMvc.get().uri("/api/tesoreria/core/facultad/disenho/2/0")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].geograficaId").isEqualTo(3);
    }

    @Test
    void findByIdDevuelve400SiNoExiste() {
        when(service.findByFacultadId(99))
                .thenThrow(new um.tesoreria.core.hexagonal.dependencias.facultad.application.exception.FacultadException(99));

        mockMvc.get().uri("/facultad/99")
                .assertThat().hasStatus(400);
    }
}
