package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaDeudaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.CuotaPeriodo;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.mapper.ChequeraCuotaDtoMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChequeraCuotaControllerTest {

    private final ChequeraCuotaService service = mock(ChequeraCuotaService.class);
    private final ChequeraCuotaDeudaService deudaService = mock(ChequeraCuotaDeudaService.class);
    private final ChequeraSerieService chequeraSerieService = mock(ChequeraSerieService.class);
    private final CalculateDeudaUseCase calculateDeudaUseCase = mock(CalculateDeudaUseCase.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        var controller = new ChequeraCuotaController(service, deudaService, chequeraSerieService,
                calculateDeudaUseCase, new ChequeraCuotaDtoMapper());
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void exponeLosPeriodosConElMismoContrato() throws Exception {
        when(service.findAllPeriodosLectivo(37)).thenReturn(List.of(new CuotaPeriodo(3, 2026, 13353L)));

        mockMvc.perform(get("/chequeraCuota/periodos/lectivo/37"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].mes").value(3))
                .andExpect(jsonPath("$[0].anho").value(2026))
                .andExpect(jsonPath("$[0].cantidad").value(13353));
    }
}
