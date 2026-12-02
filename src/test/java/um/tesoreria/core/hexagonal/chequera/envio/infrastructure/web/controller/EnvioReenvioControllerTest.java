package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.chequera.envio.application.exception.EnvioException;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitud;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitudEstado;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.ReenviarChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.mapper.EnvioSolicitudDtoMapper;

import java.lang.reflect.Method;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebMvcTest(EnvioReenvioController.class)
@Import(EnvioSolicitudDtoMapper.class)
class EnvioReenvioControllerTest {

    private static final Long CHEQUERA_ID = 331541L;
    private static final UUID SOLICITUD_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ReenviarChequeraUseCase useCase;

    @Test
    void reenviaYDevuelveAceptadoConLaSolicitud() {
        when(useCase.reenviar(CHEQUERA_ID, true, false, 64L)).thenReturn(solicitud());

        mockMvc.post().uri("/api/tesoreria/core/envio/chequera/reenvio")
                .header("X-User-Id", "64")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"chequeraId\":331541,\"copiaInformes\":true,\"codigoBarras\":false}")
                .assertThat().hasStatus(202)
                .bodyJson()
                .extractingPath("$.estado").isEqualTo("PENDIENTE");
    }

    @Test
    void traduceElEnvioEnCursoAConflicto() {
        when(useCase.reenviar(any(), any(), any(), any()))
                .thenThrow(new EnvioException("ENVIO_EN_CURSO", "El envío está en curso"));

        mockMvc.post().uri("/api/tesoreria/core/envio/chequera/reenvio")
                .header("X-User-Id", "64")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"chequeraId\":331541}")
                .assertThat().hasStatus(409)
                .bodyJson()
                .extractingPath("$.codigo").isEqualTo("ENVIO_EN_CURSO");
    }

    @Test
    void sinChequeraEsUnFiltroInvalido() {
        when(useCase.reenviar(null, null, null, 64L))
                .thenThrow(new EnvioException("ENVIO_FILTRO_INVALIDO", "Falta la chequera a reenviar"));

        mockMvc.post().uri("/api/tesoreria/core/envio/chequera/reenvio")
                .header("X-User-Id", "64")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .assertThat().hasStatus(400);
    }

    @Test
    void elReenvioExigePermisoDeEjecucion() throws NoSuchMethodException {
        Method metodo = EnvioReenvioController.class.getMethod("reenviar",
                um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto.EnvioReenvioRequest.class,
                Long.class);
        RequierePermiso permiso = metodo.getAnnotation(RequierePermiso.class);

        assertThat(permiso).isNotNull();
        assertThat(permiso.value()).isEqualTo("chequeras.envio.ejecutar");
    }

    private static EnvioSolicitud solicitud() {
        return EnvioSolicitud.builder()
                .solicitudId(SOLICITUD_ID)
                .chequeraId(CHEQUERA_ID)
                .facultadId(15)
                .tipoChequeraId(400)
                .chequeraSerieId(1567L)
                .lectivoId(37)
                .origen("MANUAL")
                .dedupeKey("CHEQUERA:" + CHEQUERA_ID)
                .estado(EnvioSolicitudEstado.PENDIENTE)
                .intentos(0)
                .build();
    }

}
