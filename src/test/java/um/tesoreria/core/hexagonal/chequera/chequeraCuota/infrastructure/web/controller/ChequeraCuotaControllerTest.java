package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaDeudaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.CuotaPeriodo;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.DeudaChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.mapper.ChequeraCuotaDtoMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChequeraCuotaControllerTest {

    private final ChequeraCuotaService service = mock(ChequeraCuotaService.class);
    private final ChequeraCuotaDeudaService deudaService = mock(ChequeraCuotaDeudaService.class);
    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase =
            mock(GetChequeraSerieByUniqueUseCase.class);
    private final CalculateDeudaUseCase calculateDeudaUseCase = mock(CalculateDeudaUseCase.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        var controller = new ChequeraCuotaController(service, deudaService, getChequeraSerieByUniqueUseCase,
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

    @Test
    void exponeLaDeudaConLosAliasLegacy() throws Exception {
        when(getChequeraSerieByUniqueUseCase.getByUnique(4, 101, 2861L))
                .thenReturn(Optional.of(ChequeraSerie.builder()
                        .facultadId(4).tipoChequeraId(101).chequeraSerieId(2861L)
                        .personaId(new BigDecimal("48411959")).documentoId(1)
                        .lectivoId(37).alternativaId(2).chequeraId(351592L).build()));
        when(calculateDeudaUseCase.calculateDeudaExtended(any(CalculateDeudaUseCase.SerieDeuda.class)))
                .thenReturn(DeudaChequera.builder()
                        .personaId(new BigDecimal("48411959")).documentoId(1)
                        .facultadId(4).facultad("Facultad de Ciencias de la Salud")
                        .tipochequeraId(101).tipochequera("Preuniversitario")
                        .chequeraserieId(2861L).lectivoId(37).lectivo("Lectivo 2026 - 2027")
                        .alternativaId(2).total(new BigDecimal("150000.00"))
                        .deuda(new BigDecimal("150000.00")).cuotas(1).chequeraId(351592L)
                        .build());

        mockMvc.perform(get("/chequeraCuota/deuda/4/101/2861"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deuda").value(150000.00))
                .andExpect(jsonPath("$.tipochequeraId").value(101))
                .andExpect(jsonPath("$.tipoChequeraId").value(101))
                .andExpect(jsonPath("$.chequeraserieId").value(2861))
                .andExpect(jsonPath("$.chequeraSerieId").value(2861))
                .andExpect(jsonPath("$.facultad").value("Facultad de Ciencias de la Salud"));
    }
}
