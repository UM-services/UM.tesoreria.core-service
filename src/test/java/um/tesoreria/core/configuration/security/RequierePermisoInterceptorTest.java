package um.tesoreria.core.configuration.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.application.exception.PermisoEfectivoException;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivo;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.in.GetPermisosEfectivosUseCase;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequierePermisoInterceptorTest {

    @Mock
    private GetPermisosEfectivosUseCase getPermisosEfectivosUseCase;

    static class Target {
        @RequierePermiso("pagos.reembolsos")
        public void anotado() {
        }

        public void libre() {
        }
    }

    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void autenticar(String userId) {
        if (userId == null) {
            SecurityContextHolder.clearContext();
            return;
        }
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userId, null, List.of()));
    }

    private HandlerMethod handler(String metodo) {
        try {
            return new HandlerMethod(new Target(), Target.class.getMethod(metodo));
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    void endpointNoAnotado_pasaAunqueHayaIdentidad() throws Exception {
        autenticar("1");
        var interceptor = new RequierePermisoInterceptor(getPermisosEfectivosUseCase);

        boolean result = interceptor.preHandle(new MockHttpServletRequest(), response, handler("libre"));

        assertThat(result).isTrue();
        verifyNoInteractions(getPermisosEfectivosUseCase);
    }

    @Test
    void endpointAnotado_conPermiso_pasa() throws Exception {
        autenticar("1");
        when(getPermisosEfectivosUseCase.getPermisosEfectivos(1L))
                .thenReturn(PermisoEfectivo.builder().userId(1L).permisos(List.of("pagos.reembolsos")).build());
        var interceptor = new RequierePermisoInterceptor(getPermisosEfectivosUseCase);

        boolean result = interceptor.preHandle(new MockHttpServletRequest(), response, handler("anotado"));

        assertThat(result).isTrue();
    }

    @Test
    void endpointAnotado_sinElPermiso_devuelve403() {
        autenticar("1");
        when(getPermisosEfectivosUseCase.getPermisosEfectivos(1L))
                .thenReturn(PermisoEfectivo.builder().userId(1L).permisos(List.of("otro.permiso")).build());
        var interceptor = new RequierePermisoInterceptor(getPermisosEfectivosUseCase);

        assertThatThrownBy(() -> interceptor.preHandle(new MockHttpServletRequest(), response, handler("anotado")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
    }

    @Test
    void endpointAnotado_sinIdentidadEnSecurityContext_devuelve403_aunqueVengaHeader() {
        var request = new MockHttpServletRequest();
        request.addHeader(RequierePermisoInterceptor.USER_ID_HEADER, "1");
        var interceptor = new RequierePermisoInterceptor(getPermisosEfectivosUseCase);

        assertThatThrownBy(() -> interceptor.preHandle(request, response, handler("anotado")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
        verifyNoInteractions(getPermisosEfectivosUseCase);
    }

    @Test
    void endpointAnotado_usuarioInexistente_devuelve403() {
        autenticar("9");
        when(getPermisosEfectivosUseCase.getPermisosEfectivos(9L))
                .thenThrow(new PermisoEfectivoException("no existe"));
        var interceptor = new RequierePermisoInterceptor(getPermisosEfectivosUseCase);

        assertThatThrownBy(() -> interceptor.preHandle(new MockHttpServletRequest(), response, handler("anotado")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN));
    }
}
