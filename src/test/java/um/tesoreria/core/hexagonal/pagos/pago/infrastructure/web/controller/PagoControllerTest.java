package um.tesoreria.core.hexagonal.pagos.pago.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.pagos.pago.application.service.PagoService;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.ItemAsiento;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.Pago;
import um.tesoreria.core.hexagonal.pagos.pago.infrastructure.web.mapper.PagoDtoMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(PagoController.class)
@Import(PagoDtoMapper.class)
class PagoControllerTest {

    @Autowired
    MockMvcTester mockMvc;
    @MockitoBean
    PagoService service;

    @Test
    void exponePagosEItemsConLasRutasLegacy() {
        OffsetDateTime fecha = OffsetDateTime.parse("2026-12-20T00:00:00Z");
        when(service.getPagos(3, fecha)).thenReturn(List.of(Pago.builder()
                .facultadId(1).tipoChequeraId(2).chequeraSerieId(100L).productoId(3).alternativaId(1)
                .cuotaId(4).orden(1).fecha(fecha).importePagado(new BigDecimal("50.00")).reemplazo((byte) 0)
                .chequeraPagoId(9L).tipoPagoId(3).build()));
        when(service.getItems(3, fecha)).thenReturn(List.of(ItemAsiento.builder()
                .fecha(fecha).numeroCuenta(new BigDecimal("1110001")).debita((byte) 1)
                .importe(new BigDecimal("50.00")).build()));

        mockMvc.get().uri("/api/tesoreria/core/pago/pagos/3/2026-12-20T00:00:00Z")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].chequeraPagoId").isEqualTo(9);
        mockMvc.get().uri("/api/tesoreria/core/pago/items/3/2026-12-20T00:00:00Z")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].debita").isEqualTo(1);
    }
}
