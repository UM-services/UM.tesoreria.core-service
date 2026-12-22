package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.compras.proveedor.application.service.ProveedorService;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.service.OrdenPagoService;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.NotificacionOrdenPagoPort;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.mapper.OrdenPagoDtoMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(OrdenPagoController.class)
@Import(OrdenPagoDtoMapper.class)
class OrdenPagoControllerConcurrenciaTest {

    @Autowired
    private MockMvcTester mockMvc;
    @MockitoBean
    private OrdenPagoService ordenPagoService;
    @MockitoBean
    private ProveedorService proveedorService;
    @MockitoBean
    private NotificacionOrdenPagoPort notificacionOrdenPagoPort;

    @Test
    void unAltaCuyoBloqueoVenceDevuelve409SinTocarOtrosErrores() {
        when(ordenPagoService.create(any())).thenThrow(new CannotAcquireLockException("lock wait timeout"));

        mockMvc.post().uri("/api/tesoreria/core/pagos/ordenPago")
                .contentType("application/json")
                .content("{\"proveedorId\":1,\"comprobanteId\":6,\"facturas\":[{\"proveedorMovimientoId\":10,\"pago\":40}],\"valores\":[]}")
                .assertThat().hasStatus(409)
                .bodyJson().extractingPath("$.error").isEqualTo("CONFLICTO_CONCURRENCIA");
    }
}
