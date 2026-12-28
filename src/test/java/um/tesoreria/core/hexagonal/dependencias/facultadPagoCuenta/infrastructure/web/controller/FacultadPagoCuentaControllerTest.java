package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.application.service.FacultadPagoCuentaService;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.model.FacultadPagoCuenta;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.web.mapper.FacultadPagoCuentaDtoMapper;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;

@WebMvcTest(FacultadPagoCuentaController.class)
@Import(FacultadPagoCuentaDtoMapper.class)
class FacultadPagoCuentaControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private FacultadPagoCuentaService service;

    @Test
    void devuelveLaCuentaPorUniqueEnAmbasRutas() {
        when(service.findByUnique(1, 3)).thenReturn(FacultadPagoCuenta.builder()
                .facultadPagoCuentaId(9L).facultadId(1).tipoPagoId(3)
                .cuenta(new BigDecimal("11100000001")).build());

        mockMvc.get().uri("/api/tesoreria/core/facultadpagocuenta/unique/1/3")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.cuenta").isEqualTo(11100000001L);
        mockMvc.get().uri("/facultadpagocuenta/unique/1/3")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.facultadPagoCuentaId").isEqualTo(9);
    }
}
