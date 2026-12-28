package um.tesoreria.core.hexagonal.notificacion.infrastructure.web.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.nio.charset.StandardCharsets;

import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.MailChequeraUseCase;
import um.tesoreria.core.hexagonal.notificacion.domain.ports.in.NotificacionUseCase;
import um.tesoreria.core.hexagonal.notificacion.infrastructure.web.mapper.NotificacionDtoMapper;

@WebMvcTest(NotificacionController.class)
@Import(NotificacionDtoMapper.class)
class NotificacionControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private NotificacionUseCase service;

    @MockitoBean
    private MailChequeraUseCase mailChequeraUseCase;

    private static final String BASE = "/api/tesoreria/core/notificacion";

    @Test
    void endpointsDeChequeraDeleganEnMailChequeraConSuStatus() {
        when(mailChequeraUseCase.notificaDeudorChequera(1, 2, 3L)).thenReturn("Solicitud de envío en proceso");
        when(mailChequeraUseCase.notaDeudorChequera(1, 2, 3L)).thenReturn("Texto");

        for (String ruta : new String[] {BASE + "/notifyDeudorChequera/1/2/3",
                "/notificacion/notifyDeudorChequera/1/2/3"}) {
            mockMvc.get().uri(ruta).assertThat().hasStatus(202)
                    .body().isEqualTo("Solicitud de envío en proceso".getBytes(StandardCharsets.UTF_8));
        }
        mockMvc.get().uri(BASE + "/notaDeudorChequera/1/2/3").assertThat().hasStatusOk()
                .body().isEqualTo("Texto".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void deudorSuspendidoMapeaElCuerpoYResponde202() {
        when(service.notifyDeudorSuspendido(any())).thenReturn("Solicitud de envío en proceso");

        mockMvc.post().uri(BASE + "/deudorSuspendido").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"personaSuspendidoId":7,"personaId":10,"documentoId":2,"facultadId":1,"geograficaId":3}""")
                .assertThat().hasStatus(202)
                .body().isEqualTo("Solicitud de envío en proceso".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void pagoProveedorResponde202() {
        when(service.notifyPagoProveedor(55L)).thenReturn("Solicitud de envío en proceso");

        mockMvc.get().uri(BASE + "/pagoProveedor/55").assertThat().hasStatus(202)
                .body().isEqualTo("Solicitud de envío en proceso".getBytes(StandardCharsets.UTF_8));
    }

}
