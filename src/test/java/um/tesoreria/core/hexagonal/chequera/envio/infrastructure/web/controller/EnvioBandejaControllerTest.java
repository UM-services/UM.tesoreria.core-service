package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaEstado;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaItem;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaPagina;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaResumen;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.ConsultarBandejaEnvioUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.mapper.BandejaEnvioDtoMapper;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebMvcTest(EnvioBandejaController.class)
@Import(BandejaEnvioDtoMapper.class)
class EnvioBandejaControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ConsultarBandejaEnvioUseCase useCase;

    @MockitoBean
    private SedeAccessValidator sedeAccessValidator;

    private static EnvioBandejaResumen resumen() {
        return new EnvioBandejaResumen(37, 2, 1, 10, 7, 3, 1, 0, 0, null, 12L, "EN_PROCESO");
    }

    private static EnvioBandejaItem item() {
        return new EnvioBandejaItem(342038L, 2, 520, 446L, 1, new BigDecimal("1001"), 1,
                "ABALLAY MURUA, Luna Martina", "Matrícula y Arancel", "a@b.com", null,
                true, false, EnvioBandejaEstado.PENDIENTE, null, null, null, 0, null);
    }

    @Test
    void devuelveElResumenPorAlcance() {
        when(sedeAccessValidator.resolverGeografica(9L, 1)).thenReturn(1);
        when(useCase.resumen(37, 2, 1)).thenReturn(List.of(resumen()));

        mockMvc.post().uri("/api/tesoreria/core/envio/chequera/bandeja/resumen")
                .header("X-User-Id", "9")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"lectivoId":37,"facultadId":2,"geograficaId":1}
                        """)
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].pendientes").isEqualTo(3);
    }

    @Test
    void devuelveLaPaginaDelDetalleConElEstado() {
        when(sedeAccessValidator.resolverGeografica(9L, 1)).thenReturn(1);
        when(useCase.items(any())).thenReturn(
                new EnvioBandejaPagina(List.of(item()), 0, 25, 1, 1));

        mockMvc.post().uri("/api/tesoreria/core/envio/chequera/bandeja/items")
                .header("X-User-Id", "9")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"lectivoId":37,"facultadId":2,"geograficaId":1,"estado":"PENDIENTE","page":0,"size":25}
                        """)
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.items[0].estado").isEqualTo("PENDIENTE");
    }

    @Test
    void fuerzaLaSedeDelOperadorEnElDetalle() {
        when(sedeAccessValidator.resolverGeografica(eq(9L), any())).thenReturn(5);
        when(useCase.items(any())).thenReturn(
                new EnvioBandejaPagina(List.of(), 0, 25, 0, 0));

        mockMvc.post().uri("/api/tesoreria/core/envio/chequera/bandeja/items")
                .header("X-User-Id", "9")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"lectivoId":37,"geograficaId":1}
                        """)
                .assertThat().hasStatusOk();

        org.mockito.Mockito.verify(useCase).items(
                org.mockito.ArgumentMatchers.argThat(filtro -> filtro.getGeograficaId() == 5));
    }

    @Test
    void losEndpointsExigenPermisoDeConsulta() throws NoSuchMethodException {
        for (String metodo : List.of("resumen", "items")) {
            Method method = EnvioBandejaController.class.getMethod(metodo,
                    um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto.BandejaEnvioRequest.class,
                    Long.class);
            RequierePermiso permiso = method.getAnnotation(RequierePermiso.class);
            assertThat(permiso).isNotNull();
            assertThat(permiso.value()).isEqualTo("chequeras.envio.consultar");
        }
    }
}
