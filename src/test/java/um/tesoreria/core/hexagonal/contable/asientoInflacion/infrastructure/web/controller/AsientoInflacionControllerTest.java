package um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.contable.asiento.domain.model.AsientoContableLinea;
import um.tesoreria.core.hexagonal.contable.asiento.domain.model.AsientoContableResultado;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.web.mapper.AsientoContableDtoMapper;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.VarianteInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in.GenerarAsientoInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.exception.AsientoConflictoException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@WebMvcTest(AsientoInflacionController.class)
@Import(AsientoContableDtoMapper.class)
class AsientoInflacionControllerTest {

    private static final String BASE = "/api/tesoreria/core/asientoInflacion";

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private GenerarAsientoInflacionUseCase useCase;

    @Test
    void generaElAsientoDeResultadoYDevuelveElResumen() {
        when(useCase.generar(15, VarianteInflacion.RESULTADO)).thenReturn(new AsientoContableResultado(
                OffsetDateTime.of(2027, 2, 28, 0, 0, 0, 0, ZoneOffset.UTC), 77, "Asiento Inflación",
                new BigDecimal("200"), new BigDecimal("200"), true,
                List.of(new AsientoContableLinea(new BigDecimal("40101020001"), "Sueldos", (byte) 1,
                        new BigDecimal("200")))));

        var respuesta = mockMvc.post().uri(BASE + "/15/resultado").exchange();

        assertThat(respuesta).hasStatusOk();
        assertThat(respuesta).bodyJson().extractingPath("$.orden").isEqualTo(77);
        assertThat(respuesta).bodyJson().extractingPath("$.vinculo").isEqualTo("Asiento Inflación");
        assertThat(respuesta).bodyJson().extractingPath("$.cuadra").isEqualTo(true);
    }

    @Test
    void laVarianteBienesUsoSeRutaConGuion() {
        when(useCase.generar(15, VarianteInflacion.BIENES_USO)).thenReturn(new AsientoContableResultado(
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
        when(useCase.generar(99, VarianteInflacion.RESULTADO)).thenThrow(
                new AsientoInflacionException(Codigo.EJERCICIO_INEXISTENTE, "No existe el ejercicio 99"));

        assertThat(mockMvc.post().uri(BASE + "/99/resultado").exchange()).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void unEjercicioBloqueadoResponde409() {
        when(useCase.generar(15, VarianteInflacion.RESULTADO)).thenThrow(
                new AsientoInflacionException(Codigo.EJERCICIO_BLOQUEADO, "El ejercicio 15 está bloqueado"));

        assertThat(mockMvc.post().uri(BASE + "/15/resultado").exchange()).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void unAsientoConLineasAjenasResponde409() {
        when(useCase.generar(15, VarianteInflacion.RESULTADO))
                .thenThrow(new AsientoConflictoException("El asiento tiene líneas de otro comprobante"));

        assertThat(mockMvc.post().uri(BASE + "/15/resultado").exchange()).hasStatus(HttpStatus.CONFLICT);
    }

}