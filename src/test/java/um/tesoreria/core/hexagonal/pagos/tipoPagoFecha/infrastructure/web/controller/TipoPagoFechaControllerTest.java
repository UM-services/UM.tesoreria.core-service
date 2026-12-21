package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.application.service.TipoPagoFechaService;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFecha;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.web.mapper.TipoPagoFechaDtoMapper;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(TipoPagoFechaController.class)
@Import(TipoPagoFechaDtoMapper.class)
class TipoPagoFechaControllerTest {

    @Autowired
    MockMvcTester mockMvc;
    @MockitoBean
    TipoPagoFechaService service;

    @Test
    void devuelveElJsonLegacyEnAmbasRutas() {
        OffsetDateTime fecha = OffsetDateTime.parse("2026-12-20T00:00:00Z");
        when(service.findAllByFecha(fecha)).thenReturn(List.of(TipoPagoFecha.builder()
                .uniqueId("id-1").tipoPagoId(3).fecha(fecha).build()));

        mockMvc.get().uri("/api/tesoreria/core/tipopagofecha/fecha/2026-12-20T00:00:00Z")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].uniqueId").isEqualTo("id-1");
        mockMvc.get().uri("/tipopagofecha/fecha/2026-12-20T00:00:00Z")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].tipoPagoId").isEqualTo(3);
    }
}
