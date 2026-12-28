package um.tesoreria.core.hexagonal.contable.asientoManual.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.contable.asientoManual.application.exception.AsientoManualConflictoException;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.AsientoManualLinea;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.AsientoManualResultado;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.ports.in.AsientoManualUseCase;
import um.tesoreria.core.hexagonal.contable.asientoManual.infrastructure.web.mapper.AsientoManualDtoMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(AsientoManualController.class)
@Import(AsientoManualDtoMapper.class)
class AsientoManualControllerTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 11, 17, 0, 0, 0, 0, ZoneOffset.UTC);

    @Autowired MockMvcTester mockMvc;
    @MockitoBean AsientoManualUseCase service;

    private AsientoManualResultado resultado() {
        return new AsientoManualResultado(FECHA, 7, "Registro de Asiento",
                new BigDecimal("100.00"), new BigDecimal("100.00"), true,
                List.of(new AsientoManualLinea(new BigDecimal("10102040001"), "Banco",
                        (byte) 1, new BigDecimal("100.00"))));
    }

    @Test
    void registraEnRutaCanonicaYDevuelveContrato() {
        when(service.registrar(eq(FECHA), eq(7), eq("Ajuste"), any())).thenReturn(resultado());

        var respuesta = mockMvc.post().uri("/api/tesoreria/core/asientoManual")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fecha":"2026-11-17T00:00:00Z","numero":7,"concepto":"Ajuste",
                         "lineas":[{"numeroCuenta":10102040001,"debita":1,"importe":100.00}]}
                        """)
                .assertThat().hasStatusOk();

        respuesta.bodyJson().extractingPath("$.orden").isEqualTo(7);
        respuesta.bodyJson().extractingPath("$.vinculo").isEqualTo("Registro de Asiento");
        respuesta.bodyJson().extractingPath("$.lineas[0].nombreCuenta").isEqualTo("Banco");
        verify(service).registrar(eq(FECHA), eq(7), eq("Ajuste"), any());
    }

    @Test
    void consultaYEliminaPorFechaYOrden() {
        when(service.consultar(FECHA, 7)).thenReturn(resultado());

        mockMvc.get().uri("/api/tesoreria/core/asientoManual/2026-11-17T00:00:00Z/7")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.totalDebe").isEqualTo(100.00);

        mockMvc.delete().uri("/api/tesoreria/core/asientoManual/2026-11-17T00:00:00Z/7")
                .assertThat().hasStatus(204);

        verify(service).eliminar(FECHA, 7);
    }

    @Test
    void conflictoDeBorradoResponde409ConJson() {
        org.mockito.Mockito.doThrow(new AsientoManualConflictoException("El asiento tiene líneas de otro comprobante"))
                .when(service).eliminar(FECHA, 7);

        var respuesta = mockMvc.delete().uri("/api/tesoreria/core/asientoManual/2026-11-17T00:00:00Z/7")
                .assertThat().hasStatus(409);

        respuesta.bodyJson().extractingPath("$.status").isEqualTo(409);
        respuesta.bodyJson().extractingPath("$.error").isEqualTo("CONFLICTO");
        respuesta.bodyJson().extractingPath("$.message").isEqualTo("El asiento tiene líneas de otro comprobante");
    }
}
