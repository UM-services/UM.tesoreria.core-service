package um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.contable.asientoApertura.application.exception.AsientoAperturaException;
import um.tesoreria.core.hexagonal.contable.asientoApertura.application.exception.AsientoAperturaException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.AsientoAperturaLinea;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.AsientoAperturaResultado;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.ports.in.AsientoAperturaUseCase;
import um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.web.mapper.AsientoAperturaDtoMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(AsientoAperturaController.class)
@Import(AsientoAperturaDtoMapper.class)
class AsientoAperturaControllerTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 3, 1, 0, 0, 0, 0, ZoneOffset.UTC);

    @Autowired MockMvcTester mockMvc;
    @MockitoBean AsientoAperturaUseCase service;

    private AsientoAperturaResultado resultado() {
        return new AsientoAperturaResultado(FECHA, null, "Asiento Apertura",
                new BigDecimal("100.00"), new BigDecimal("100.00"), true,
                List.of(new AsientoAperturaLinea(new BigDecimal("10102040001"), "Banco",
                        (byte) 1, new BigDecimal("100.00"))));
    }

    @Test
    void previewDevuelveElContratoJson() {
        when(service.preview(15, 93)).thenReturn(resultado());

        var respuesta = mockMvc.post().uri("/api/tesoreria/core/asientoApertura/15/preview")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"referencia\":93}")
                .assertThat().hasStatusOk();

        respuesta.bodyJson().extractingPath("$.vinculo").isEqualTo("Asiento Apertura");
        respuesta.bodyJson().extractingPath("$.cuadra").isEqualTo(true);
        respuesta.bodyJson().extractingPath("$.lineas[0].nombreCuenta").isEqualTo("Banco");
        respuesta.bodyJson().extractingPath("$.lineas[0].debita").isEqualTo(1);
        verify(service).preview(15, 93);
    }

    @Test
    void registrarMapeaLineasDelRequest() {
        when(service.registrar(eq(15), eq("Apertura"), any())).thenReturn(resultado());

        mockMvc.post().uri("/api/tesoreria/core/asientoApertura/15")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"concepto":"Apertura","lineas":[
                          {"numeroCuenta":10102040001,"debita":1,"importe":100.00}
                        ]}
                        """)
                .assertThat().hasStatusOk();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<AsientoAperturaLinea>> lineas = ArgumentCaptor.forClass(List.class);
        verify(service).registrar(eq(15), eq("Apertura"), lineas.capture());
        assertThat(lineas.getValue()).singleElement().satisfies(linea -> {
            assertThat(linea.numeroCuenta()).isEqualByComparingTo("10102040001");
            assertThat(linea.debita()).isEqualTo((byte) 1);
            assertThat(linea.importe()).isEqualByComparingTo("100.00");
        });
    }

    @Test
    void errorDeNegocioConservaStatusYJson() {
        when(service.preview(15, null)).thenThrow(
                new AsientoAperturaException(Codigo.REFERENCIA_INVALIDA, "Falta la referencia"));

        var respuesta = mockMvc.post().uri("/api/tesoreria/core/asientoApertura/15/preview")
                .contentType(MediaType.APPLICATION_JSON).content("{}")
                .assertThat().hasStatus(400);

        respuesta.bodyJson().extractingPath("$.status").isEqualTo(400);
        respuesta.bodyJson().extractingPath("$.error").isEqualTo("REFERENCIA_INVALIDA");
        respuesta.bodyJson().extractingPath("$.message").isEqualTo("Falta la referencia");
    }
}
