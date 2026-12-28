package um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.academico.cargoMateria.application.service.CargoMateriaService;
import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.model.CargoMateria;
import um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.web.mapper.CargoMateriaDtoMapper;

import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(CargoMateriaController.class)
@Import(CargoMateriaDtoMapper.class)
class CargoMateriaControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private CargoMateriaService service;

    @Test
    void findAllExposesDomainFields() {
        when(service.findAll()).thenReturn(List.of(
                CargoMateria.builder().cargomateriaId(7).nombre("Titular").precedencia(1).build()));

        mockMvc.get().uri("/api/tesoreria/core/cargomateria/")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].cargomateriaId").isEqualTo(7);
        mockMvc.get().uri("/api/tesoreria/core/cargomateria/")
                .assertThat().bodyJson().extractingPath("$[0].nombre").isEqualTo("Titular");
    }
}
