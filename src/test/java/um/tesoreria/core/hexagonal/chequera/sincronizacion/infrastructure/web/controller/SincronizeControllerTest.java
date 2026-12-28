package um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.ports.in.SincronizeUseCase;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@WebMvcTest(SincronizeController.class)
class SincronizeControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private SincronizeUseCase service;

    @Test
    void sincronizeInstitucionalDevuelve204() {
        assertThat(mockMvc.get().uri("/sincronize/institucional/37/1")).hasStatus(
                org.springframework.http.HttpStatus.NO_CONTENT);
        assertThat(mockMvc.get().uri("/api/tesoreria/core/sincronize/institucional/37/1")).hasStatus(
                org.springframework.http.HttpStatus.NO_CONTENT);
        verify(service, org.mockito.Mockito.times(2)).sincronizeInstitucional(37, 1);
    }

    @Test
    void sincronizeCarreraAlumnoYFacultadDevuelven204() {
        assertThat(mockMvc.get().uri("/sincronize/carreraalumno/1/100/2")).hasStatus(
                org.springframework.http.HttpStatus.NO_CONTENT);
        verify(service).sincronizeCarreraAlumno(1, new BigDecimal("100"), 2);
        assertThat(mockMvc.get().uri("/sincronize/carrera/1")).hasStatus(
                org.springframework.http.HttpStatus.NO_CONTENT);
        verify(service).sincronizeCarrera(1);
    }
}
