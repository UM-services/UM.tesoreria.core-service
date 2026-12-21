package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.ChequeraSerieEstadoException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.HabilitacionDeudorException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.TesoreriaEstadoGatewayException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.service.EstadoChequeraService;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.EstadoChequera;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.CuotaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.DebitoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.EstadoCuota;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ProductoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.mapper.EstadoChequeraDtoMapper;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.mapper.HabilitacionDeudorDtoMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebMvcTest(EstadoChequeraController.class)
@Import({EstadoChequeraDtoMapper.class, HabilitacionDeudorDtoMapper.class})
class EstadoChequeraControllerTest {

    private static final String URL = "/api/tesoreria/core/chequera/estado/1/2/12345/1";

    @Autowired
    private MockMvcTester mockMvc;
    @MockitoBean
    private EstadoChequeraService service;
    @MockitoBean
    private SedeAccessValidator sedeAccessValidator;

    @Test
    void exposesTheEstadoChequeraWithTheContractReportServiceExpects() {
        CuotaEstado cuota = new CuotaEstado(1, 6, 2026, LocalDate.of(2026, 6, 10), new BigDecimal("182000.00"),
                0, LocalDate.of(2026, 6, 19), new BigDecimal("182000.00"), "D2026062301_30000000000", EstadoCuota.PAGADA);
        ProductoEstado producto = new ProductoEstado(1, "Matrícula", "Matrícula", 2,
                new BigDecimal("375000.00"), new BigDecimal("182000.00"), new BigDecimal("193000.00"), List.of(cuota));
        DebitoEstado debito = new DebitoEstado(5, new BigDecimal("364000.00"), LocalDate.of(2026, 7, 22),
                "1234567890123456789012", "Débito Directo", LocalDateTime.of(2026, 7, 3, 13, 30), true, "0011000100");
        when(service.getEstadoChequera(1, 2, 12345L, 1)).thenReturn(new EstadoChequera(1, "Facultad de Ingeniería", 2,
                "Matrícula y Arancel", 12345L, new BigDecimal("12345678"), "MUÑOZ", "Ana Ejemplo", "Ciclo Completo",
                "Lectivo 2026 - 2027", new BigDecimal("0.15"), "Rapipago", 1, true, List.of(producto), List.of(debito)));

        var response = mockMvc.get().uri(URL)
                .accept(MediaType.APPLICATION_JSON)
                .assertThat()
                .hasStatusOk();

        response.bodyJson().extractingPath("$.facultadNombre").isEqualTo("Facultad de Ingeniería");
        response.bodyJson().extractingPath("$.personaId").isEqualTo(12345678);
        response.bodyJson().extractingPath("$.personaApellido").isEqualTo("MUÑOZ");
        response.bodyJson().extractingPath("$.hpum").isEqualTo(true);
        response.bodyJson().extractingPath("$.tipoImpresionNombre").isEqualTo("Rapipago");
        response.bodyJson().extractingPath("$.becaPorcentaje").isEqualTo(0.15);
        response.bodyJson().extractingPath("$.alternativaId").isEqualTo(1);
        response.bodyJson().extractingPath("$.productos[0].nombre").isEqualTo("Matrícula");
        response.bodyJson().extractingPath("$.productos[0].tituloCuota").isEqualTo("Matrícula");
        response.bodyJson().extractingPath("$.productos[0].totalCuotas").isEqualTo(2);
        response.bodyJson().extractingPath("$.productos[0].total").isEqualTo(375000.0);
        response.bodyJson().extractingPath("$.productos[0].deuda").isEqualTo(193000.0);
        response.bodyJson().extractingPath("$.productos[0].cuotas[0].estado").isEqualTo("PAGADA");
        response.bodyJson().extractingPath("$.productos[0].cuotas[0].primerVencimiento").isEqualTo("2026-06-10");
        response.bodyJson().extractingPath("$.productos[0].cuotas[0].fechaPago").isEqualTo("2026-06-19");
        response.bodyJson().extractingPath("$.productos[0].cuotas[0].referenciaPago").isEqualTo("D2026062301_30000000000");
        response.bodyJson().extractingPath("$.debitos[0].tipoDebito").isEqualTo("Débito Directo");
        response.bodyJson().extractingPath("$.debitos[0].fechaVencimiento").isEqualTo("2026-07-22");
        response.bodyJson().extractingPath("$.debitos[0].fechaEnvio").isEqualTo("2026-07-03T13:30:00");
        response.bodyJson().extractingPath("$.debitos[0].rechazado").isEqualTo(true);
        response.bodyJson().extractingPath("$.debitos[0].motivoRechazo").isEqualTo("0011000100");
    }

    @Test
    void respondsBadRequestWhenTheChequeraDoesNotExist() {
        when(service.getEstadoChequera(1, 2, 12345L, 1)).thenThrow(new ChequeraSerieEstadoException(1, 2, 12345L));

        mockMvc.get().uri(URL)
                .accept(MediaType.APPLICATION_JSON)
                .assertThat()
                .hasStatus(400);
    }

    @Test
    void recalculaElPagadoYDevuelveLaCantidadDeCuotas() {
        when(service.recalcularPagado(1, 2, 12345L)).thenReturn(3);

        var response = mockMvc.post().uri(
                        "/api/tesoreria/core/chequera/estado/1/2/12345/recalcularPagado")
                .header("X-User-Id", "5")
                .assertThat()
                .hasStatusOk();

        response.bodyJson().extractingPath("$.cuotas").isEqualTo(3);
    }

    @Test
    void devuelveLaHabilitacionDeudor() {
        when(service.findHabilitacionDeudor(1, 2, 12345L)).thenReturn(new HabilitacionDeudor(
                true, 10L, new BigDecimal("1500.50"), true, LocalDate.of(2026, 12, 31), "obs"));

        var response = mockMvc.get().uri(
                        "/api/tesoreria/core/chequera/estado/1/2/12345/habilitacionDeudor")
                .header("X-User-Id", "5")
                .assertThat()
                .hasStatusOk();

        response.bodyJson().extractingPath("$.existe").isEqualTo(true);
        response.bodyJson().extractingPath("$.tesoreriaEstadoId").isEqualTo(10);
        response.bodyJson().extractingPath("$.deudaActual").isEqualTo(1500.5);
        response.bodyJson().extractingPath("$.manual").isEqualTo(true);
        response.bodyJson().extractingPath("$.fechaTope").isEqualTo("2026-12-31");
        response.bodyJson().extractingPath("$.observaciones").isEqualTo("obs");
    }

    @Test
    void guardaLaHabilitacionDeudor() {
        when(service.saveHabilitacionDeudor(eq(1), eq(2), eq(12345L), any())).thenReturn(
                new HabilitacionDeudor(true, 10L, new BigDecimal("1500.50"), true,
                        LocalDate.of(2026, 12, 31), "obs"));

        var response = mockMvc.put().uri(
                        "/api/tesoreria/core/chequera/estado/1/2/12345/habilitacionDeudor")
                .header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "manual": true,
                          "fechaTope": "2026-12-31",
                          "observaciones": "obs"
                        }
                        """)
                .assertThat()
                .hasStatusOk();

        response.bodyJson().extractingPath("$.manual").isEqualTo(true);
        response.bodyJson().extractingPath("$.fechaTope").isEqualTo("2026-12-31");
        response.bodyJson().extractingPath("$.deudaActual").isEqualTo(1500.5);
    }

    @Test
    void respondeNotFoundCuandoLaChequeraNoExisteEnHabilitacion() {
        when(service.findHabilitacionDeudor(1, 2, 12345L))
                .thenThrow(new ChequeraSerieEstadoException(1, 2, 12345L));

        mockMvc.get().uri(
                        "/api/tesoreria/core/chequera/estado/1/2/12345/habilitacionDeudor")
                .header("X-User-Id", "5")
                .assertThat()
                .hasStatus(404);
    }

    @Test
    void respondeBadRequestCuandoLaHabilitacionNoValida() {
        when(service.saveHabilitacionDeudor(eq(1), eq(2), eq(12345L), any()))
                .thenThrow(new HabilitacionDeudorException("Faltan OBSERVACIONES"));

        mockMvc.put().uri(
                        "/api/tesoreria/core/chequera/estado/1/2/12345/habilitacionDeudor")
                .header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "manual": true,
                          "fechaTope": "2026-12-31",
                          "observaciones": ""
                        }
                        """)
                .assertThat()
                .hasStatus(400);
    }
}