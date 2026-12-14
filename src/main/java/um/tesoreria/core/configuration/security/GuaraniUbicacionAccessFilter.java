package um.tesoreria.core.configuration.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.filter.OncePerRequestFilter;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.application.exception.PermisoEfectivoException;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivo;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.in.GetPermisosEfectivosUseCase;

import java.io.IOException;
import java.util.Set;

/**
 * Defensa en profundidad para las escrituras de {@code guaraniUbicacion}.
 *
 * <p>El gateway ya exige el permiso, pero core queda expuesto en 8092. Este
 * filtro valida el JWT y el permiso también en el propio core; los GET del
 * catálogo no se tocan.</p>
 */
@RequiredArgsConstructor
public class GuaraniUbicacionAccessFilter extends OncePerRequestFilter {

    private static final String PREFIX = "/api/tesoreria/core/guaraniUbicacion";
    private static final String PERMISO = "guarani.ubicaciones.administrar";
    private static final Set<String> MUTATING = Set.of("POST", "PUT", "PATCH", "DELETE");

    private final JwtDecoder jwtDecoder;
    private final GetPermisosEfectivosUseCase getPermisosEfectivosUseCase;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!request.getRequestURI().startsWith(PREFIX)
                || !MUTATING.contains(request.getMethod().toUpperCase())) {
            filterChain.doFilter(request, response);
            return;
        }
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Falta token");
            return;
        }
        try {
            Jwt jwt = jwtDecoder.decode(authorization.substring(7));
            Long userId = Long.valueOf(jwt.getSubject());
            PermisoEfectivo efectivo = getPermisosEfectivosUseCase.getPermisosEfectivos(userId);
            if (efectivo.getPermisos() == null || !efectivo.getPermisos().contains(PERMISO)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Permiso requerido: " + PERMISO);
                return;
            }
        } catch (RuntimeException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Token o permisos inválidos");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
