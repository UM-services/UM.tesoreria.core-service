package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPeriodo;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoPeriodoUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.mapper.ContratoDtoMapper;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.mapper.ContratoPeriodoDtoMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(ContratoPeriodoController.class)
@Import({ContratoPeriodoDtoMapper.class, ContratoDtoMapper.class})
class ContratoPeriodoControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ContratoPeriodoUseCase service;

    @Test
    void findAllByContratoDevuelvePeriodos() {
        when(service.findAllByContrato(7L)).thenReturn(List.of(periodo()));
        assertThat(mockMvc.get().uri("/contratoperiodo/contrato/7"))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].contratoPeriodoId").isEqualTo(3);
        assertThat(mockMvc.get().uri("/api/tesoreria/core/contratoperiodo/contrato/7"))
                .hasStatusOk();
    }

    @Test
    void findByPeriodoDevuelveElPeriodo() {
        when(service.findByPeriodo(7L, 2026, 12)).thenReturn(periodo());
        assertThat(mockMvc.get().uri("/contratoperiodo/periodo/7/2026/12"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.anho").isEqualTo(2026);
    }

    @Test
    void addYDeleteMantienenElContratoHttp() {
        when(service.add(any(ContratoPeriodo.class))).thenReturn(periodo());
        assertThat(mockMvc.post().uri("/contratoperiodo/")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"contratoId\":7,\"anho\":2026,\"mes\":12,\"importe\":100}"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.contratoPeriodoId").isEqualTo(3);

        assertThat(mockMvc.delete().uri("/contratoperiodo/3")).hasStatus(
                org.springframework.http.HttpStatus.NO_CONTENT);
        verify(service).deleteByContratoPeriodoId(3L);
    }

    @Test
    void updateDevuelveElPeriodoActualizado() {
        when(service.update(any(ContratoPeriodo.class), eq(3L))).thenReturn(periodo());
        assertThat(mockMvc.put().uri("/contratoperiodo/3")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"contratoId\":7,\"anho\":2026,\"mes\":12,\"importe\":100}"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.contratoId").isEqualTo(7);
    }

    private static ContratoPeriodo periodo() {
        return ContratoPeriodo.builder().contratoPeriodoId(3L).contratoId(7L).anho(2026).mes(12)
                .importe(new BigDecimal("100")).marcaTemporal((byte) 0).build();
    }
}
