package um.tesoreria.core.configuration.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.time.Instant;
import java.util.Collections;
import java.util.Enumeration;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtIdentityRequestFilterTest {

    @Mock
    private JwtDecoder jwtDecoder;

    @Test
    void jwtValidoExponeElSubjectComoXUserId() throws Exception {
        when(jwtDecoder.decode("token-38")).thenReturn(jwt("38"));
        MockHttpServletRequest request = request(null);
        request.addHeader("Authorization", "Bearer token-38");
        AtomicReference<String> userId = new AtomicReference<>();

        filter().doFilter(request, new MockHttpServletResponse(), capturar(userId));

        assertThat(userId.get()).isEqualTo("38");
    }

    @Test
    void jwtValidoTienePrioridadSobreHeaderSpoofeado() throws Exception {
        when(jwtDecoder.decode("token-38")).thenReturn(jwt("38"));
        MockHttpServletRequest request = request("99");
        request.addHeader("Authorization", "Bearer token-38");
        AtomicReference<String> userId = new AtomicReference<>();

        filter().doFilter(request, new MockHttpServletResponse(), capturar(userId));

        assertThat(userId.get()).isEqualTo("38");
    }

    @Test
    void sinJwtOcultaElHeaderDeIdentidadDelCliente() throws Exception {
        MockHttpServletRequest request = request("59");
        AtomicReference<String> userId = new AtomicReference<>();

        filter().doFilter(request, new MockHttpServletResponse(), capturar(userId));

        assertThat(userId.get()).isNull();
        verify(jwtDecoder, org.mockito.Mockito.never()).decode(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void jwtInvalidoNoCaeAlHeaderDeIdentidadDelCliente() throws Exception {
        when(jwtDecoder.decode("token-malo")).thenThrow(new JwtException("firma inválida"));
        MockHttpServletRequest request = request("59");
        request.addHeader("Authorization", "Bearer token-malo");
        AtomicReference<String> userId = new AtomicReference<>();

        filter().doFilter(request, new MockHttpServletResponse(), capturar(userId));

        assertThat(userId.get()).isNull();
    }

    @Test
    void jwtConSubjectNoNumericoNoSeUsaYNoCaeAlHeader() throws Exception {
        when(jwtDecoder.decode("token-raro")).thenReturn(jwt("no-es-numero"));
        MockHttpServletRequest request = request("59");
        request.addHeader("Authorization", "Bearer token-raro");
        AtomicReference<String> userId = new AtomicReference<>();

        filter().doFilter(request, new MockHttpServletResponse(), capturar(userId));

        assertThat(userId.get()).isNull();
    }

    @Test
    void elWrapperExponeElHeaderEnMayusculasYMinusculas() throws Exception {
        when(jwtDecoder.decode("token-38")).thenReturn(jwt("38"));
        MockHttpServletRequest request = request(null);
        request.addHeader("Authorization", "Bearer token-38");
        AtomicReference<Enumeration<String>> headers = new AtomicReference<>();

        filter().doFilter(request, new MockHttpServletResponse(), (req, res) ->
                headers.set(((HttpServletRequest) req).getHeaders("x-user-id")));

        assertThat(Collections.list(headers.get())).containsExactly("38");
    }

    private JwtIdentityRequestFilter filter() {
        return new JwtIdentityRequestFilter(jwtDecoder);
    }

    private MockHttpServletRequest request(String userId) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (userId != null) {
            request.addHeader("X-User-Id", userId);
        }
        return request;
    }

    private FilterChain capturar(AtomicReference<String> value) {
        return (req, res) -> value.set(((HttpServletRequest) req).getHeader("X-User-Id"));
    }

    private Jwt jwt(String subject) {
        return Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject(subject)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .claim("login", "usuario")
                .claim("geograficaId", 1)
                .build();
    }
}
