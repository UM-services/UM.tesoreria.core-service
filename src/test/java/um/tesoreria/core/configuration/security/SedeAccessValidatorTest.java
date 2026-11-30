package um.tesoreria.core.configuration.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.usuarios.usuario.application.service.UsuarioService;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SedeAccessValidatorTest {

    @Mock
    private UsuarioService usuarioService;
    @Mock
    private ChequeraSerieService chequeraSerieService;
    @InjectMocks
    private SedeAccessValidator validator;

    @Test
    void administradorPuedeOperarSobreCualquierSede() {
        when(usuarioService.findByUserId(7L)).thenReturn(Optional.of(usuario(5, (byte) 1)));

        Usuario result = validator.validarGeografica(7L, 9);

        assertThat(result.getUserId()).isEqualTo(7L);
        verify(chequeraSerieService, never()).findByUnique(1, 2, 3L);
    }

    @Test
    void usuarioCentralPuedeOperarSobreCualquierSede() {
        when(usuarioService.findByUserId(7L)).thenReturn(Optional.of(usuario(0, (byte) 0)));

        validator.validarGeografica(7L, 9);
    }

    @Test
    void usuarioDeOtraSedeEsRechazado() {
        when(usuarioService.findByUserId(7L)).thenReturn(Optional.of(usuario(5, (byte) 0)));

        assertStatusForbidden(() -> validator.validarGeografica(7L, 9));
    }

    @Test
    void chequeraDeOtraSedeEsRechazada() {
        when(usuarioService.findByUserId(7L)).thenReturn(Optional.of(usuario(5, (byte) 0)));
        when(chequeraSerieService.findByUnique(1, 2, 3L))
                .thenReturn(ChequeraSerie.builder().geograficaId(9).build());

        assertStatusForbidden(() -> validator.validarChequera(7L, 1, 2, 3L));
    }

    @Test
    void chequeraDeLaMismaSedeEsAceptada() {
        when(usuarioService.findByUserId(7L)).thenReturn(Optional.of(usuario(5, (byte) 0)));
        when(chequeraSerieService.findByUnique(1, 2, 3L))
                .thenReturn(ChequeraSerie.builder().geograficaId(5).build());

        Usuario result = validator.validarChequera(7L, 1, 2, 3L);

        assertThat(result.getUserId()).isEqualTo(7L);
    }

    @Test
    void sinIdentidadEsRechazado() {
        assertStatusForbidden(() -> validator.validarGeografica(null, 9));
        verify(usuarioService, never()).findByUserId(null);
    }

    @Test
    void usuarioInexistenteEsRechazado() {
        when(usuarioService.findByUserId(7L)).thenReturn(Optional.empty());

        assertStatusForbidden(() -> validator.validarGeografica(7L, 9));
    }

    private void assertStatusForbidden(Runnable action) {
        assertThatThrownBy(action::run)
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.FORBIDDEN));
    }

    private Usuario usuario(Integer geograficaId, Byte administrador) {
        return Usuario.builder()
                .userId(7L)
                .login("usuario")
                .geograficaId(geograficaId)
                .administrador(administrador)
                .build();
    }

}
