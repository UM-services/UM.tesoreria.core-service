package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.controller;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.AjusteContrato;
import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoAcreditacionService;
import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoRioService;
import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoToolService;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoAcreditacion;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.mapper.ContratoFacturaDtoMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(ContratoToolController.class)
class ContratoToolControllerTest {

    private static final OffsetDateTime REFERENCIA = OffsetDateTime.parse("2026-12-01T00:00:00Z");

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ContratoToolService service;

    @MockitoBean
    private ContratoRioService rioService;

    @MockitoBean
    private ContratoAcreditacionService acreditacionService;

    @MockitoBean
    private ContratoFacturaDtoMapper facturaMapper;

    @Test
    void resetMarcaTemporalOk() {
        when(service.resetMarcaTemporal(5L)).thenReturn(true);

        assertThat(mockMvc.get().uri("/contratotool/reset/marca/temporal/5"))
                .hasStatusOk()
                .bodyText().isEqualTo("true");
    }

    @Test
    void previewAjusteDevuelveLaProyeccion() {
        when(service.previewAjuste(any(), any())).thenReturn(new AjusteContrato(REFERENCIA, new BigDecimal("10"),
                List.of(new AjusteContrato.Item(7L, new BigDecimal("100"), 1, 1, 2, REFERENCIA, REFERENCIA,
                        new BigDecimal("1000"), new BigDecimal("1000"), new BigDecimal("1100"))),
                new BigDecimal("1000"), new BigDecimal("1100")));

        assertThat(mockMvc.post().uri("/contratotool/ajuste/preview")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("{\"referencia\":\"2026-12-01T00:00:00Z\",\"porcentaje\":10}"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.cantidad").isEqualTo(1);

        assertThat(mockMvc.post().uri("/contratotool/ajuste/preview")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("{\"referencia\":\"2026-12-01T00:00:00Z\",\"porcentaje\":10}"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.items[0].canonNuevo").isEqualTo(1100);
    }

    @Test
    void previewAjusteRechazaPorcentajeCero() {
        assertThat(mockMvc.post().uri("/contratotool/ajuste/preview")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content("{\"referencia\":\"2026-12-01T00:00:00Z\",\"porcentaje\":0}"))
                .hasStatus(org.springframework.http.HttpStatus.BAD_REQUEST);
    }

    @Test
    void generarRioDevuelveElArchivo() {
        when(rioService.generar(any())).thenReturn("contenido".getBytes());

        assertThat(mockMvc.get().uri("/contratotool/rio/2026-12-01T00:00:00Z"))
                .hasStatusOk()
                .bodyText().isEqualTo("contenido");
    }

    @Test
    void previewAcreditacionDevuelveAceptadosYRechazos() {
        when(acreditacionService.previsualizar(any(), any(), any(), any()))
                .thenReturn(new ContratoAcreditacion(REFERENCIA, 1, 2026, 12,
                        List.of(new ContratoAcreditacion.Aceptado(1L, new BigDecimal("100"), 1, "Apellido, Nombre",
                                100L, "20123456789", "0720000000000000000000", new BigDecimal("1500"),
                                "0720000000000000000000", List.of())),
                        List.of(new ContratoAcreditacion.Rechazo(2L, new BigDecimal("200"), 1, "Otro",
                                "CBU no Santander")),
                        new BigDecimal("1500"), 1, null));

        assertThat(mockMvc.get().uri("/contratotool/acreditacion/preview/2026-12-01T00:00:00Z/1/2026/12"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.cantidad").isEqualTo(1);
    }
}
