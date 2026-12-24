package um.tesoreria.core.hexagonal.academico.plan.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.academico.plan.application.service.PlanService;
import um.tesoreria.core.hexagonal.academico.plan.infrastructure.web.controller.PlanController;
import um.tesoreria.core.hexagonal.academico.plan.infrastructure.web.mapper.PlanDtoMapper;

import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(PlanController.class)
@Import(PlanDtoMapper.class)
class PlanControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private PlanService service;

    @Test
    void findAllByFacultadConRutaCanonica() {
        when(service.findAllByFacultadId(1)).thenReturn(List.of());

        mockMvc.get().uri("/plan/facultad/1")
                .assertThat().hasStatusOk();
    }

    @Test
    void findAllByFacultadConAliasLegacyDeGestion() {
        when(service.findAllByFacultadId(1)).thenReturn(List.of());

        mockMvc.get().uri("/plan/1")
                .assertThat().hasStatusOk();
    }
}
