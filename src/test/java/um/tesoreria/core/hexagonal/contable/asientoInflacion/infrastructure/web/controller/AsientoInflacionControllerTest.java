package um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionConflictoException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.AsientoInflacionLinea;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.AsientoInflacionResultado;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.VarianteInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in.AsientoInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in.GenerarAsientoInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.mapper.AsientoInflacionDtoMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(AsientoInflacionController.class)
@Import(AsientoInflacionDtoMapper.class)
class AsientoInflacionControllerTest {

    private static final String BASE = "/api/tesoreria/core/asientoInflacion";

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private AsientoInflacionUseCase service;

    @MockitoBean
    private GenerarAsientoInflacionUseCase generarUseCase;

    @Test
    void generaElAsientoDeResultadoYDevuelveElResumen() {
        when(generarUseCase.generar(15, VarianteInflacion.RESULTADO)).thenReturn(new AsientoInflacionResultado(
                OffsetDateTime.of(2027, 2, 28, 0, 0, 0, 0, ZoneOffset.UTC), 77, "Asiento Inflación",
                new BigDecimal("200"), new BigDecimal("200"), true,
                List.of(new AsientoInflacionLinea(new BigDecimal("40101020001"), "Sueldos", (byte) 1,
                        new BigDecimal("200")))));

        var respuesta = mockMvc.post().uri(BASE + "/15/resultado").exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.orden").isEqualTo(77);
        assertThat(respuesta).bodyJson().extractingPath("$.vinculo").isEqualTo("Asiento Inflación");
        assertThat(respuesta).bodyJson().extractingPath("$.cuadra").isEqualTo(true);
        assertThat(respuesta).bodyJson().extractingPath("$.lineas[0].nombreCuenta").isEqualTo("Sueldos");
    }

    @Test
    void laVarianteBienesUsoSeRutaConGuion() {
        when(generarUseCase.generar(15, VarianteInflacion.BIENES_USO)).thenReturn(new AsientoInflacionResultado(
                OffsetDateTime.of(2027, 2, 28, 0, 0, 0, 0, ZoneOffset.UTC), 88, "Asiento Inflación",
                BigDecimal.ZERO, BigDecimal.ZERO, true, List.of()));

        assertThat(mockMvc.post().uri(BASE + "/15/bienes-uso").exchange()).hasStatusOk();
    }

    @Test
    void unaVarianteDesconocidaResponde400() {
        assertThat(mockMvc.post().uri(BASE + "/15/otra").exchange()).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void unEjercicioInexistenteResponde404() {
        when(generarUseCase.generar(99, VarianteInflacion.RESULTADO)).thenThrow(
                new AsientoInflacionException(Codigo.EJERCICIO_INEXISTENTE, "No existe el ejercicio 99"));

        assertThat(mockMvc.post().uri(BASE + "/99/resultado").exchange()).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void unEjercicioBloqueadoResponde409() {
        when(generarUseCase.generar(15, VarianteInflacion.RESULTADO)).thenThrow(
                new AsientoInflacionException(Codigo.EJERCICIO_BLOQUEADO, "El ejercicio 15 está bloqueado"));

        assertThat(mockMvc.post().uri(BASE + "/15/resultado").exchange()).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void unAsientoConLineasAjenasResponde409() {
        when(generarUseCase.generar(15, VarianteInflacion.RESULTADO))
                .thenThrow(new AsientoInflacionConflictoException("El asiento tiene líneas de otro comprobante"));

        assertThat(mockMvc.post().uri(BASE + "/15/resultado").exchange()).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void losGetExistentesConservan204() {
        assertThat(mockMvc.get().uri(BASE + "/resultado/15").exchange()).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(mockMvc.get().uri(BASE + "/bienesuso/15").exchange()).hasStatus(HttpStatus.NO_CONTENT);
        verify(service).generateAsientoInflacionResultado(15);
        verify(service).generateAsientoInflacionBienesUso(15);
    }
}
