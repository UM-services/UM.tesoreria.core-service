package um.tesoreria.core.configuration.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.dependencias.dependencia.application.service.DependenciaService;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.Dependencia;
import um.tesoreria.core.hexagonal.usuarios.usuario.application.service.UsuarioService;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.application.service.UsuarioChequeraFacultadService;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.application.service.UsuarioChequeraGeograficaService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScopeValidatorTest {

    @Mock
    private UsuarioService usuarioService;
    @Mock
    private DependenciaService dependenciaService;
    @Mock
    private UsuarioChequeraFacultadService usuarioChequeraFacultadService;
    @Mock
    private UsuarioChequeraGeograficaService usuarioChequeraGeograficaService;

    private ScopeValidator validator;

    @BeforeEach
    void setUp() {
        validator = new ScopeValidator(usuarioService, dependenciaService,
                usuarioChequeraFacultadService, usuarioChequeraGeograficaService);
        lenient().when(usuarioChequeraFacultadService.findAllByUserId(org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.of());
        lenient().when(usuarioChequeraGeograficaService.findAllByUserId(org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.of());
    }

    @Test
    void administradorYCentralSonGlobales() {
        when(usuarioService.findByUserId(1L)).thenReturn(Optional.of(
                Usuario.builder().userId(1L).geograficaId(9).administrador((byte) 1).build()));
        when(usuarioService.findByUserId(2L)).thenReturn(Optional.of(
                Usuario.builder().userId(2L).geograficaId(1).administrador((byte) 0).build()));

        assertThatCode(() -> validator.validarGeografica(1L, 99)).doesNotThrowAnyException();
        assertThatCode(() -> validator.validarFacultad(2L, 88)).doesNotThrowAnyException();
    }

    @Test
    void usuarioDeSedeSoloAccedeASuSedeYSuFacultadPorDependencia() {
        Usuario usuario = Usuario.builder().userId(7L).geograficaId(5)
                .dependenciaId(3).administrador((byte) 0).build();
        when(usuarioService.findByUserId(7L)).thenReturn(Optional.of(usuario));
        Dependencia dependencia = new Dependencia();
        dependencia.setFacultadId(6);
        when(dependenciaService.findByDependenciaId(3)).thenReturn(dependencia);

        assertThatCode(() -> validator.validarGeografica(7L, 5)).doesNotThrowAnyException();
        assertThatThrownBy(() -> validator.validarGeografica(7L, 9))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> org.assertj.core.api.Assertions.assertThat(
                        ((ResponseStatusException) e).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
        assertThatCode(() -> validator.validarFacultad(7L, 6)).doesNotThrowAnyException();
        assertThatThrownBy(() -> validator.validarFacultad(7L, 8))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void usuarioInexistenteEsRechazado() {
        when(usuarioService.findByUserId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> validator.validarGeografica(99L, 5))
                .isInstanceOf(ResponseStatusException.class);
    }
}
