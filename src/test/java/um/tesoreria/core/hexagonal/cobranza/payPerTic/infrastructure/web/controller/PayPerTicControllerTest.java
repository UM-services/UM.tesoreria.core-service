package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.PayPerTic;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in.PayPerTicUseCase;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.mapper.PayPerTicDtoMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(PayPerTicController.class)
@Import(PayPerTicDtoMapper.class)
class PayPerTicControllerTest {

    private static final String BASE = "/api/tesoreria/core/paypertic";

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private PayPerTicUseCase service;

    @Test
    void findAllByPeriodoDevuelveLosCamposEsperados() {
        OffsetDateTime paymentdate = OffsetDateTime.of(2026, 12, 20, 3, 15, 30, 0, ZoneOffset.UTC);
        when(service.findAllByPeriodo(paymentdate.minusDays(1), paymentdate)).thenReturn(List.of(
                PayPerTic.builder().payperticId("pay-1").externaltransactionId("ext-1")
                        .amount(new BigDecimal("123.45")).paymentdate(paymentdate).importado((byte) 0).build()));

        var respuesta = mockMvc.get().uri(BASE + "/periodo/{desde}/{hasta}",
                paymentdate.minusDays(1).toString(), paymentdate.toString()).exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$[0].payperticId").isEqualTo("pay-1");
        assertThat(respuesta).bodyJson().extractingPath("$[0].externaltransactionId").isEqualTo("ext-1");
        assertThat(respuesta).bodyJson().extractingPath("$[0].amount").isEqualTo(123.45);
        assertThat(respuesta).bodyJson().extractingPath("$[0].paymentdate").isEqualTo("2026-12-20T03:15:30Z");
        assertThat(respuesta).bodyJson().extractingPath("$[0].importado").isEqualTo(0);
    }

    @Test
    void updateTomaElIdDelPathYPersisteElBody() {
        OffsetDateTime paymentdate = OffsetDateTime.of(2026, 12, 20, 3, 15, 30, 0, ZoneOffset.UTC);
        PayPerTic actualizado = PayPerTic.builder().payperticId("pay-1").externaltransactionId("ext-2")
                .amount(new BigDecimal("50.00")).paymentdate(paymentdate).importado((byte) 1).build();
        when(service.update(any(PayPerTic.class), eq("pay-1"))).thenReturn(actualizado);

        var respuesta = mockMvc.put().uri(BASE + "/{payperticId}", "pay-1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "externaltransactionId": "ext-2",
                          "amount": 50.00,
                          "paymentdate": "2026-12-20T03:15:30Z",
                          "importado": 1
                        }
                        """)
                .exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.payperticId").isEqualTo("pay-1");
        assertThat(respuesta).bodyJson().extractingPath("$.externaltransactionId").isEqualTo("ext-2");
        assertThat(respuesta).bodyJson().extractingPath("$.paymentdate").isEqualTo("2026-12-20T03:15:30Z");
        verify(service).update(any(PayPerTic.class), eq("pay-1"));
    }

}
