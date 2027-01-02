package um.tesoreria.core.configuration.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerMapping;

import java.lang.reflect.Method;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ScopeEnforcementInterceptorTest {

    static class Target {
        public void handler() {
        }
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private HandlerMethod handler() throws Exception {
        Method method = Target.class.getMethod("handler");
        return new HandlerMethod(new Target(), method);
    }

    private void authenticate(String name) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(name, null, java.util.List.of()));
    }

    private MockHttpServletRequest requestWithVars(Map<String, String> vars) {
        var request = new MockHttpServletRequest();
        request.setAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE, vars);
        return request;
    }

    @Test
    void validaGeograficaYFacultadDelUsuario() throws Exception {
        authenticate("7");
        ScopeValidator validator = mock(ScopeValidator.class);
        var interceptor = new ScopeEnforcementInterceptor(validator);

        boolean result = interceptor.preHandle(
                requestWithVars(Map.of("geograficaId", "5", "facultadId", "3")),
                new MockHttpServletResponse(), handler());

        assertThat(result).isTrue();
        verify(validator).validarGeografica(7L, 5);
        verify(validator).validarFacultad(7L, 3);
    }

    @Test
    void propagaEl403CuandoElAlcanceNoCoincide() throws Exception {
        authenticate("7");
        ScopeValidator validator = mock(ScopeValidator.class);
        doThrow(new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.FORBIDDEN, "otra sede"))
                .when(validator).validarGeografica(7L, 9);
        var interceptor = new ScopeEnforcementInterceptor(validator);

        assertThatThrownBy(() -> interceptor.preHandle(
                requestWithVars(Map.of("geograficaId", "9")),
                new MockHttpServletResponse(), handler()))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
    }

    @Test
    void validaTambienParametrosDeQuery() throws Exception {
        authenticate("7");
        ScopeValidator validator = mock(ScopeValidator.class);
        var interceptor = new ScopeEnforcementInterceptor(validator);
        var request = new MockHttpServletRequest();
        request.setParameter("geograficaId", "9");
        request.setParameter("facultadId", "4");

        interceptor.preHandle(request, new MockHttpServletResponse(), handler());

        verify(validator).validarGeografica(7L, 9);
        verify(validator).validarFacultad(7L, 4);
    }

    @Test
    void servicioNoSeValidaContraAlcanceDeUsuario() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("service", null,
                        java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_SERVICE"))));
        ScopeValidator validator = mock(ScopeValidator.class);
        var interceptor = new ScopeEnforcementInterceptor(validator);

        boolean result = interceptor.preHandle(
                requestWithVars(Map.of("geograficaId", "9")),
                new MockHttpServletResponse(), handler());

        assertThat(result).isTrue();
        verify(validator, org.mockito.Mockito.never()).validarGeografica(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }
}
