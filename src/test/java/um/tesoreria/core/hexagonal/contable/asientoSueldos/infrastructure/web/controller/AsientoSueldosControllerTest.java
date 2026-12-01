package um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosResultado;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.ConsultarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.EliminarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.RegistrarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.mapper.AsientoSueldosDtoMapper;

@WebMvcTest(AsientoSueldosController.class)
@Import(AsientoSueldosDtoMapper.class)
class AsientoSueldosControllerTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC);

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private RegistrarAsientoSueldosUseCase registrar;

    @MockitoBean
    private EliminarAsientoSueldosUseCase eliminar;

    @MockitoBean
    private ConsultarAsientoSueldosUseCase consultar;

    private AsientoSueldosResultado resultado() {
        return new AsientoSueldosResultado(FECHA, 7, "Asiento de Sueldos 11/2026",
                new BigDecimal("100.00"), new BigDecimal("100.00"), true,
                List.of(new AsientoSueldosLinea(new BigDecimal("20101010002"), "Sueldos a pagar",
                        (byte) 0, new BigDecimal("100.00"), "Sueldos 11/2026")));
    }

    @Test
    void registraEnRutaCanonica() {
        when(registrar.registrar(any(), any(), any(), any(), any())).thenReturn(resultado());

        mockMvc.post().uri("/api/tesoreria/core/asientoSueldos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fecha":"2026-11-30T00:00:00Z","numero":7,"concepto":"Sueldos 11/2026",
                         "lineas":[{"numeroCuenta":20101010002,"debita":0,"importe":100.00}]}
                        """)
                .assertThat().hasStatusOk();

        verify(registrar).registrar(any(), eq(7), any(), eq("Sueldos 11/2026"), any());
    }

    @Test
    void consultaPorFechaYOrden() {
        when(consultar.consultar(any(), eq(7))).thenReturn(resultado());

        mockMvc.get().uri("/api/tesoreria/core/asientoSueldos/2026-11-30T00:00:00Z/7")
                .assertThat().hasStatusOk();
    }

    @Test
    void eliminaPorFechaYOrden() {
        mockMvc.delete().uri("/api/tesoreria/core/asientoSueldos/2026-11-30T00:00:00Z/7")
                .assertThat().hasStatus(204);

        verify(eliminar).eliminar(any(), eq(7));
    }
}
