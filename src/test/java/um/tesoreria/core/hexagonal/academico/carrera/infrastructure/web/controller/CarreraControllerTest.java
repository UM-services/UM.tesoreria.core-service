package um.tesoreria.core.hexagonal.academico.carrera.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.academico.carrera.application.exception.CarreraException;
import um.tesoreria.core.hexagonal.academico.carrera.application.service.CarreraService;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.web.mapper.CarreraDtoMapper;

import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(CarreraController.class)
@Import(CarreraDtoMapper.class)
class CarreraControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private CarreraService service;

    @Test
    void findAllByFacultadReturnsList() {
        when(service.findAllByFacultadId(1)).thenReturn(List.of(
                Carrera.builder().uniqueId(9L).facultadId(1).planId(2).carreraId(3).nombre("Sistemas").build()));

        mockMvc.get().uri("/api/tesoreria/core/carrera/facultad/1")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].nombre").isEqualTo("Sistemas");
    }

    @Test
    void findByIdNotFoundReturns404() {
        when(service.findByUniqueId(99L)).thenThrow(new CarreraException(99L));

        mockMvc.get().uri("/carrera/99")
                .assertThat().hasStatus(404);
    }

    @Test
    void findByUniqueNotFoundReturns404() {
        when(service.findByFacultadIdAndPlanIdAndCarreraId(1, 2916, 5))
                .thenThrow(new CarreraException(1, 2916, 5));

        mockMvc.get().uri("/api/tesoreria/core/carrera/unique/1/2916/5")
                .assertThat().hasStatus(404);
    }
}
