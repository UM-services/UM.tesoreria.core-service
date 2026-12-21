package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.exception.CoeficienteInflacionNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.FindCoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.SaveCoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.mapper.CoeficienteInflacionDtoMapper;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebMvcTest(CoeficienteInflacionController.class)
@Import(CoeficienteInflacionDtoMapper.class)
class CoeficienteInflacionControllerTest {

    private static final String BASE = "/api/tesoreria/core/coeficienteInflacion";

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private FindCoeficienteInflacionUseCase findUseCase;
    @MockitoBean
    private SaveCoeficienteInflacionUseCase saveUseCase;

    @Test
    void devuelveElCoeficienteDelMes() {
        when(findUseCase.findByUnique(2026, 5)).thenReturn(CoeficienteInflacion.builder()
                .coeficienteinflacionId(3L).anho(2026).mes(5).coeficiente(new BigDecimal("1.0200")).build());

        var respuesta = mockMvc.get().uri(BASE + "/2026/5").exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.mes").isEqualTo(5);
        assertThat(respuesta).bodyJson().extractingPath("$.coeficiente").isEqualTo(1.02);
    }

    @Test
    void sinRegistroResponde404() {
        when(findUseCase.findByUnique(2026, 5)).thenThrow(new CoeficienteInflacionNoEncontradoException(2026, 5));

        assertThat(mockMvc.get().uri(BASE + "/2026/5").exchange()).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void guardaElCoeficienteYResponde200() {
        when(saveUseCase.guardar(eq(2026), eq(5), any())).thenReturn(CoeficienteInflacion.builder()
                .coeficienteinflacionId(3L).anho(2026).mes(5).coeficiente(new BigDecimal("1.0450")).build());

        var respuesta = mockMvc.put().uri(BASE + "/2026/5").contentType(MediaType.APPLICATION_JSON)
                .content("{\"coeficiente\":1.0450}").exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.coeficienteinflacionId").isEqualTo(3);
    }

    @Test
    void unaValidacionFallidaResponde400ConElMensaje() {
        when(saveUseCase.guardar(eq(2026), eq(13), any()))
                .thenThrow(new IllegalArgumentException("El mes debe estar entre 1 y 12"));

        var respuesta = mockMvc.put().uri(BASE + "/2026/13").contentType(MediaType.APPLICATION_JSON)
                .content("{\"coeficiente\":1.0}").exchange();

        assertThat(respuesta).hasStatus(HttpStatus.BAD_REQUEST);
    }
}