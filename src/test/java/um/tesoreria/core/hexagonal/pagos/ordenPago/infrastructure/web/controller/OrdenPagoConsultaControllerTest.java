package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoValidacionException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.service.OrdenPagoConsultaService;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDatos;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.mapper.OrdenPagoConsultaDtoMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebMvcTest(OrdenPagoConsultaController.class)
@Import(OrdenPagoConsultaDtoMapper.class)
class OrdenPagoConsultaControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private OrdenPagoConsultaService service;

    private final OrdenPagoResumen anulada = new OrdenPagoResumen(10L, 2025, 15L, 3, "Proveedor SA", "Beneficiario",
            "Concepto", OffsetDateTime.of(2025, 3, 4, 0, 0, 0, 0, ZoneOffset.UTC), new BigDecimal("1500.00"),
            OffsetDateTime.of(2025, 3, 5, 0, 0, 0, 0, ZoneOffset.UTC), 1);

    @Test
    void searchDevuelveLasOrdenesConEstado() {
        OrdenPagoFiltro filtro = new OrdenPagoFiltro(2025, null, LocalDate.of(2025, 3, 1), null, 1234L, "luz", null);
        when(service.search(eq(filtro), eq(7L))).thenReturn(List.of(anulada));

        mockMvc.post().uri("/api/tesoreria/core/pagos/ordenPago/search")
                .header("X-User-Id", "7")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"ejercicioId":2025,"desde":"2025-03-01","numeroValor":1234,"texto":"luz"}
                        """)
                .assertThat().hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$[0].proveedorMovimientoId", v -> v.assertThat().isEqualTo(10))
                .hasPathSatisfying("$[0].anulada", v -> v.assertThat().isEqualTo(true))
                .hasPathSatisfying("$[0].proveedor", v -> v.assertThat().isEqualTo("Proveedor SA"));
    }

    @Test
    void searchSinEjercicioDevuelve422() {
        when(service.search(any(), any()))
                .thenThrow(new OrdenPagoValidacionException(List.of("El ejercicio es obligatorio")));

        mockMvc.post().uri("/api/tesoreria/core/pagos/ordenPago/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .assertThat().hasStatus(422)
                .bodyJson().extractingPath("$.error").isEqualTo("VALIDACION");
    }

    @Test
    void updateDatosDevuelveLaOrdenActualizada() {
        when(service.updateDatos(eq(10L), eq(new OrdenPagoDatos("Nuevo", "Otro concepto")), eq(1L)))
                .thenReturn(anulada);

        mockMvc.put().uri("/api/tesoreria/core/pagos/ordenPago/10/datos")
                .header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombreBeneficiario":"Nuevo","concepto":"Otro concepto"}
                        """)
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.numeroComprobante").isEqualTo(15);
    }

    @Test
    void updateDatosDeOrdenInexistenteDevuelve404() {
        when(service.updateDatos(eq(99L), any(), any())).thenThrow(new OrdenPagoException(99L));

        mockMvc.put().uri("/api/tesoreria/core/pagos/ordenPago/99/datos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombreBeneficiario":"Nuevo","concepto":"Otro"}
                        """)
                .assertThat().hasStatus(404)
                .bodyJson().extractingPath("$.error").isEqualTo("NO_ENCONTRADO");
    }
}
