package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraReemplazoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraYaReemplazadaException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ReemplazoInvalidoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.service.ChequeraReemplazoService;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(ChequeraReemplazoController.class)
class ChequeraReemplazoControllerTest {

    private static final String REEMPLAZO = "/api/tesoreria/core/chequera/reemplazo";
    private static final String DESHACER = "/api/tesoreria/core/chequera/reemplazo/deshacer/10";
    private static final String REEMPLAZADAS = "/api/tesoreria/core/chequera/reemplazo/reemplazadas/1/1/2026";

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ChequeraReemplazoService service;
    @MockitoBean
    private SedeAccessValidator sedeAccessValidator;

    @Test
    void reemplazarDevuelve204() {
        when(sedeAccessValidator.validarChequera(5L, 1, 2, 3L)).thenReturn(usuario());
        when(sedeAccessValidator.validarChequera(5L, 1, 5, 9L)).thenReturn(usuario());

        mockMvc.post().uri(REEMPLAZO).header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body())
                .assertThat().hasStatus(204);

        verify(service).reemplazar(any());
    }

    @Test
    void reemplazarUnaChequeraYaReemplazadaDevuelve409() {
        when(sedeAccessValidator.validarChequera(5L, 1, 2, 3L)).thenReturn(usuario());
        when(sedeAccessValidator.validarChequera(5L, 1, 5, 9L)).thenReturn(usuario());
        doThrow(new ChequeraYaReemplazadaException(1, 2, 3L)).when(service).reemplazar(any());

        mockMvc.post().uri(REEMPLAZO).header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body())
                .assertThat().hasStatus(409);
    }

    @Test
    void reemplazoInvalidoDevuelve400() {
        when(sedeAccessValidator.validarChequera(5L, 1, 2, 3L)).thenReturn(usuario());
        when(sedeAccessValidator.validarChequera(5L, 1, 5, 9L)).thenReturn(usuario());
        doThrow(new ReemplazoInvalidoException("misma persona")).when(service).reemplazar(any());

        mockMvc.post().uri(REEMPLAZO).header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body())
                .assertThat().hasStatus(400);
    }

    @Test
    void deshacerDevuelve204() {
        when(service.findReemplazo(10L)).thenReturn(reemplazo());
        when(sedeAccessValidator.validarChequera(5L, 1, 2, 3L)).thenReturn(usuario());

        mockMvc.post().uri(DESHACER).header("X-User-Id", "5")
                .assertThat().hasStatus(204);

        verify(service).deshacer(10L);
    }

    @Test
    void deshacerUnReemplazoInexistenteDevuelve404() {
        when(service.findReemplazo(10L)).thenThrow(new ChequeraReemplazoException(10L));

        mockMvc.post().uri(DESHACER).header("X-User-Id", "5")
                .assertThat().hasStatus(404);
    }

    @Test
    void listarReemplazadasDevuelve200() {
        when(service.reemplazadas(BigDecimal.ONE, 1, 2026)).thenReturn(List.of(reemplazo()));

        mockMvc.get().uri(REEMPLAZADAS).header("X-User-Id", "5")
                .assertThat().hasStatus(200)
                .bodyJson().extractingPath("$[0].chequeraSerieId").isEqualTo(3);
    }

    private String body() {
        return """
                {
                  "facultadId": 1,
                  "tipoChequeraId": 2,
                  "chequeraSerieId": 3,
                  "facultadIdNueva": 1,
                  "tipoChequeraIdNueva": 5,
                  "chequeraSerieIdNueva": 9
                }
                """;
    }

    private ChequeraSerieReemplazo reemplazo() {
        ChequeraSerieReemplazo reemplazo = new ChequeraSerieReemplazo();
        reemplazo.setChequeraReemplazoId(10L);
        reemplazo.setFacultadId(1);
        reemplazo.setTipoChequeraId(2);
        reemplazo.setChequeraSerieId(3L);
        reemplazo.setPersonaId(BigDecimal.ONE);
        reemplazo.setDocumentoId(1);
        reemplazo.setLectivoId(2026);
        return reemplazo;
    }

    private Usuario usuario() {
        return Usuario.builder().userId(5L).login("usuario").build();
    }

}
