package um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception.ChequeraConPagosException;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.service.ChequeraEliminacionService;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(ChequeraEliminacionController.class)
class ChequeraEliminacionControllerTest {

    private static final String ELIMINAR = "/api/tesoreria/core/chequera/eliminar/1/2/3";
    private static final String DESASIGNAR = "/api/tesoreria/core/chequera/desasignar/1/2/3";

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ChequeraEliminacionService service;
    @MockitoBean
    private SedeAccessValidator sedeAccessValidator;

    @Test
    void eliminarSinPagosDevuelve204() {
        when(sedeAccessValidator.validarChequera(5L, 1, 2, 3L)).thenReturn(usuario());

        mockMvc.delete().uri(ELIMINAR).header("X-User-Id", "5")
                .assertThat().hasStatus(204);

        verify(service).eliminar(1, 2, 3L, "usuario");
    }

    @Test
    void eliminarConPagosDevuelve409() {
        when(sedeAccessValidator.validarChequera(5L, 1, 2, 3L)).thenReturn(usuario());
        doThrow(new ChequeraConPagosException(1, 2, 3L))
                .when(service).eliminar(1, 2, 3L, "usuario");

        mockMvc.delete().uri(ELIMINAR).header("X-User-Id", "5")
                .assertThat().hasStatus(409);
    }

    @Test
    void eliminarSinPermisoDeSedeDevuelve403() {
        when(sedeAccessValidator.validarChequera(5L, 1, 2, 3L))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "otra sede"));

        mockMvc.delete().uri(ELIMINAR).header("X-User-Id", "5")
                .assertThat().hasStatus(403);
    }

    @Test
    void desasignarDevuelve204() {
        when(sedeAccessValidator.validarChequera(5L, 1, 2, 3L)).thenReturn(usuario());

        mockMvc.post().uri(DESASIGNAR).header("X-User-Id", "5")
                .assertThat().hasStatus(204);

        verify(service).desasignar(1, 2, 3L);
    }

    private Usuario usuario() {
        return Usuario.builder().userId(5L).login("usuario").build();
    }

}
