package um.tesoreria.core.configuration.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.application.exception.PermisoEfectivoException;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivo;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.in.GetPermisosEfectivosUseCase;

/**
 * PEP (Policy Enforcement Point): evalúa {@link RequierePermiso} sobre el handler.
 *
 * <p>Siempre activo con la seguridad encendida y fail-closed: la identidad se toma del
 * {@code Authentication} verificado por Spring Security (nunca de headers del cliente).
 * Si el usuario no tiene el permiso o no se puede resolver su bundle → 403.</p>
 */
public class RequierePermisoInterceptor implements HandlerInterceptor {

    /** Header interno que el filtro JWT expone para controllers que aún lo leen. */
    public static final String USER_ID_HEADER = "X-User-Id";

    private final GetPermisosEfectivosUseCase getPermisosEfectivosUseCase;

    public RequierePermisoInterceptor(GetPermisosEfectivosUseCase getPermisosEfectivosUseCase) {
        this.getPermisosEfectivosUseCase = getPermisosEfectivosUseCase;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        RequierePermiso requierePermiso = resolveAnnotation(handlerMethod);
        if (requierePermiso == null) {
            return true;
        }
        if (requierePermiso.permitirServicio() && hasServiceRole()) {
            return true;
        }
        Long userId = resolveUserId();
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Falta identidad del usuario para evaluar el permiso " + requierePermiso.value());
        }
        boolean permitido;
        try {
            PermisoEfectivo efectivo = getPermisosEfectivosUseCase.getPermisosEfectivos(userId);
            permitido = efectivo.getPermisos() != null
                    && efectivo.getPermisos().contains(requierePermiso.value());
        } catch (PermisoEfectivoException e) {
            permitido = false;
        }
        if (!permitido) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Permiso requerido: " + requierePermiso.value());
        }
        return true;
    }

    private RequierePermiso resolveAnnotation(HandlerMethod handlerMethod) {
        RequierePermiso onMethod = handlerMethod.getMethodAnnotation(RequierePermiso.class);
        return onMethod != null ? onMethod : handlerMethod.getBeanType().getAnnotation(RequierePermiso.class);
    }

    private Long resolveUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        try {
            return Long.valueOf(authentication.getName());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean hasServiceRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_SERVICE".equals(authority.getAuthority()));
    }
}
