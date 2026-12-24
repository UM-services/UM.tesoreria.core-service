package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.service.CursoCargoContratadoService;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratado;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.in.GetAllCargosByPersonaUseCase;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.controller.CursoCargoContratadoController;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.mapper.CursoCargoContratadoDtoMapper;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoCargoContratadoResponse;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CursoCargoContratadoControllerTest {

    @Mock
    private CursoCargoContratadoService service;

    @Mock
    private GetAllCargosByPersonaUseCase getAllCargosByPersonaUseCase;

    private CursoCargoContratadoDtoMapper cursoCargoContratadoDtoMapper =
            new CursoCargoContratadoDtoMapper(null, null, null);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CursoCargoContratadoController controller = new CursoCargoContratadoController(service,
                getAllCargosByPersonaUseCase, cursoCargoContratadoDtoMapper);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private CursoCargoContratado sample() {
        return CursoCargoContratado.builder()
                .cursoCargoContratadoId(1L)
                .cursoId(301L)
                .anho(2026)
                .mes(9)
                .contratoId(7L)
                .personaId(new BigDecimal("1001"))
                .documentoId(1)
                .cargoTipoId(2)
                .horasSemanales(new BigDecimal("6.50"))
                .build();
    }

    @Test
    void findAllByPeriodo_devuelveLosCursosDelPeriodo() throws Exception {
        when(service.findAllByPeriodo(2026, 9)).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/core/cursocargocontratado/periodo/2026/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cursoCargoContratadoId").value(1))
                .andExpect(jsonPath("$[0].cursoId").value(301))
                .andExpect(jsonPath("$[0].cargoTipoId").value(2))
                .andExpect(jsonPath("$[0].horasSemanales").value(6.50))
                .andExpect(jsonPath("$[0].periodo").value("2026.9"));
    }
}
