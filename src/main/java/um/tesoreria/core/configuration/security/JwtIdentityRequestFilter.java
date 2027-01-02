package um.tesoreria.core.configuration.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/**
 * Resuelve la identidad del usuario desde el JWT de sesión ({@code Authorization: Bearer}).
 *
 * <p>El {@code sub} del JWT válido se expone como {@code X-User-Id} para los controllers y
 * validadores que aún lo leen. Si no hay JWT válido la identidad queda <b>vacía</b>: los
 * headers {@code X-User-Id}/{@code X-Usuario-Id} enviados por el cliente se ocultan y
 * nunca se confían (no hay fallback a headers). El rechazo de requests anónimos (401) se
 * completa en la cadena de seguridad de Spring (S3).</p>
 */
@RequiredArgsConstructor
public class JwtIdentityRequestFilter extends OncePerRequestFilter {

    public static final String USER_ID_HEADER = RequierePermisoInterceptor.USER_ID_HEADER;
    public static final String LEGACY_USER_ID_HEADER = "X-Usuario-Id";

    private final JwtDecoder jwtDecoder;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String userId = resolveUserId(request);
        filterChain.doFilter(new JwtIdentityRequestWrapper(request, userId), response);
    }

    private String resolveUserId(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        try {
            Jwt jwt = jwtDecoder.decode(authorization.substring(7));
            String subject = jwt.getSubject();
            if (subject == null || subject.isBlank()) {
                return null;
            }
            String normalized = subject.trim();
            Long.valueOf(normalized);
            return normalized;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static final class JwtIdentityRequestWrapper extends HttpServletRequestWrapper {

        private final String userId;

        private JwtIdentityRequestWrapper(HttpServletRequest request, String userId) {
            super(request);
            this.userId = userId;
        }

        @Override
        public String getHeader(String name) {
            if (isIdentityHeader(name)) {
                return userId;
            }
            return super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            if (isIdentityHeader(name)) {
                return userId == null
                        ? Collections.emptyEnumeration()
                        : Collections.enumeration(List.of(userId));
            }
            return super.getHeaders(name);
        }

        private boolean isIdentityHeader(String name) {
            return USER_ID_HEADER.equalsIgnoreCase(name) || LEGACY_USER_ID_HEADER.equalsIgnoreCase(name);
        }
    }
}
