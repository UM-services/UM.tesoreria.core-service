package um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.pagos.tipoPago.application.service.TipoPagoService;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.model.TipoPago;
import um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.web.mapper.TipoPagoDtoMapper;

import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(TipoPagoController.class)
@Import(TipoPagoDtoMapper.class)
class TipoPagoControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private TipoPagoService service;

    @Test
    void findAllReturnsTiposDePago() {
        when(service.findAll()).thenReturn(List.of(new TipoPago(1, "Efectivo")));

        mockMvc.get().uri("/api/tesoreria/core/tipopago/")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].nombre").isEqualTo("Efectivo");
    }
}
