package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoEntregadoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoEntregado;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in.GetOrdenPagoEntregadoUseCase;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@WebMvcTest(OrdenPagoEntregadoController.class)
class OrdenPagoEntregadoControllerTest {
    @Autowired MockMvcTester mockMvc;
    @MockitoBean GetOrdenPagoEntregadoUseCase service;

    @Test
    void devuelveLosCamposDeLaVista() {
        when(service.findByOrdenPagoId(10L)).thenReturn(OrdenPagoEntregado.builder().ordenPagoId(10L)
                .entregado(new BigDecimal("25.50")).build());

        var respuesta = mockMvc.get().uri("/api/tesoreria/core/ordenPagoEntregado/10").exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.ordenPagoId").isEqualTo(10);
        assertThat(respuesta).bodyJson().extractingPath("$.entregado").isEqualTo(25.5);
    }

    @Test
    void inexistenteDevuelveBadRequest() {
        when(service.findByOrdenPagoId(99L)).thenThrow(new OrdenPagoEntregadoException(99L));

        var respuesta = mockMvc.get().uri("/api/tesoreria/core/ordenPagoEntregado/99").exchange();

        assertThat(respuesta).hasStatus(400);
    }
}
