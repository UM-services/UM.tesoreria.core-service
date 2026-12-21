package um.tesoreria.core.hexagonal.academico.curso.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.academico.curso.application.exception.CursoException;
import um.tesoreria.core.hexagonal.academico.curso.application.service.CursoService;
import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import um.tesoreria.core.hexagonal.academico.curso.infrastructure.web.mapper.CursoDtoMapper;

import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(CursoController.class)
@Import(CursoDtoMapper.class)
class CursoControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private CursoService service;

    @Test
    void findAllReturnsCursos() {
        when(service.findAll()).thenReturn(List.of(new Curso(1, "Primer año", 5)));

        mockMvc.get().uri("/curso/")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].claseChequeraId").isEqualTo(5);
    }

    @Test
    void findByIdNotFoundReturns400() {
        when(service.findByCursoId(8)).thenThrow(new CursoException(8));

        mockMvc.get().uri("/curso/8")
                .assertThat().hasStatus(400);
    }

    @Test
    void findTopNotFoundReturns400() {
        when(service.findTopByClaseChequera(3)).thenThrow(new CursoException(3));

        mockMvc.get().uri("/api/tesoreria/core/curso/top/3")
                .assertThat().hasStatus(400);
    }
}
