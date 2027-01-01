package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.contratos.contrato.application.exception.ContratoFacturaException;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoEnvioResumen;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFactura;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoFacturaUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.mapper.ContratoFacturaDtoMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(ContratoFacturaController.class)
@Import(ContratoFacturaDtoMapper.class)
class ContratoFacturaControllerTest {

    private static final OffsetDateTime FECHA = OffsetDateTime.parse("2026-12-01T00:00:00Z");

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ContratoFacturaUseCase service;

    @Test
    void findAllByEnvioDevuelveLasFacturas() {
        when(service.findAllByEnvio(FECHA, 2)).thenReturn(List.of(factura()));
        assertThat(mockMvc.get().uri("/contratofactura/envio/2026-12-01T00:00:00Z/2"))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].contratofacturaId").isEqualTo(9);
        assertThat(mockMvc.get().uri("/api/tesoreria/core/contratofactura/envio/2026-12-01T00:00:00Z/2"))
                .hasStatusOk();
    }

    @Test
    void findAllEnviosDevuelveElResumen() {
        when(service.findAllEnvios(FECHA, FECHA.plusDays(1))).thenReturn(List.of(
                new ContratoEnvioResumen(FECHA, 1, 2L, new BigDecimal("300.00"))));
        assertThat(mockMvc.get().uri("/contratofactura/envios/2026-12-01T00:00:00Z/2026-12-02T00:00:00Z"))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].cantidad").isEqualTo(2);
    }

    @Test
    void findByContratofacturaIdInexistenteDevuelve404() {
        when(service.findByContratofacturaId(99L)).thenThrow(new ContratoFacturaException(99L));
        assertThat(mockMvc.get().uri("/contratofactura/99")).hasStatus(org.springframework.http.HttpStatus.NOT_FOUND);
    }

    @Test
    void addConvierteElRequestYDevuelveElDto() {
        when(service.add(any(ContratoFactura.class))).thenReturn(factura());
        assertThat(mockMvc.post().uri("/contratofactura/")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"contratoId\":7,\"comprobanteId\":1,\"numerocomprobante\":10,\"importe\":150}"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.contratofacturaId").isEqualTo(9);
        verify(service).add(any(ContratoFactura.class));
    }

    private static ContratoFactura factura() {
        return ContratoFactura.builder().contratofacturaId(9L).contratoId(7L).comprobanteId(1)
                .prefijo(0).numerocomprobante(10L).fecha(FECHA).importe(new BigDecimal("150"))
                .pendiente((byte) 1).excluido((byte) 0).envio(2).cbu("072").build();
    }
}
