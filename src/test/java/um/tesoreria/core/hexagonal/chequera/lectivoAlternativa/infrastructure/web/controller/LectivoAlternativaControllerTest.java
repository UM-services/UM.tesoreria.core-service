package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.application.exception.LectivoAlternativaException;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.application.service.LectivoAlternativaService;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.web.mapper.LectivoAlternativaDtoMapper;

import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(LectivoAlternativaController.class)
@Import(LectivoAlternativaDtoMapper.class)
class LectivoAlternativaControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private LectivoAlternativaService service;

    @Test
    void findAllByTipoReturnsList() {
        when(service.findAllByTipo(1, 37, 2, 3)).thenReturn(List.of(
                LectivoAlternativa.builder().lectivoAlternativaId(4L).titulo("Matrícula").cuotas(1).build()));

        mockMvc.get().uri("/api/tesoreria/core/lectivoAlternativa/tipo/1/37/2/3")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].titulo").isEqualTo("Matrícula");
    }

    @Test
    void findByUniqueNotFoundReturns400() {
        when(service.findByFacultadIdAndLectivoIdAndTipochequeraIdAndProductoIdAndAlternativaId(1, 37, 2, 4, 3))
                .thenThrow(new LectivoAlternativaException(1, 37, 2, 4, 3));

        mockMvc.get().uri("/api/tesoreria/core/lectivoAlternativa/unique/1/37/2/4/3")
                .assertThat().hasStatus(400);
    }
}
