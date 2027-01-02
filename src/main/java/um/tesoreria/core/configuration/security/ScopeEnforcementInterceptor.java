package um.tesoreria.core.configuration.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.util.Map;

/**
 * Aplica {@link ScopeValidator} a los {@code {geograficaId}} y {@code {facultadId}} que
 * llegan como variables de ruta. Los usuarios con alcance global y las llamadas de
 * servicio ({@code ROLE_SERVICE}) pasan; el resto se valida contra su alcance real.
 */
@RequiredArgsConstructor
public class ScopeEnforcementInterceptor implements HandlerInterceptor {

    private final ScopeValidator scopeValidator;

    @Override
    @SuppressWarnings("unchecked")
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return true;
        }
        boolean service = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_SERVICE".equals(a.getAuthority()));
        if (service) {
            return true;
        }
        Long userId;
        try {
            userId = Long.valueOf(authentication.getName());
        } catch (NumberFormatException e) {
            return true;
        }
        Object attribute = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        Map<String, String> vars = attribute instanceof Map<?, ?> raw
                ? (Map<String, String>) raw
                : Map.of();
        Integer geograficaId = firstPresent(parse(vars.get("geograficaId")),
                parse(request.getParameter("geograficaId")));
        if (geograficaId != null) {
            scopeValidator.validarGeografica(userId, geograficaId);
        }
        Integer facultadId = firstPresent(parse(vars.get("facultadId")),
                parse(request.getParameter("facultadId")));
        if (facultadId != null) {
            scopeValidator.validarFacultad(userId, facultadId);
        }
        return true;
    }

    private Integer firstPresent(Integer... values) {
        for (Integer value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private Integer parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
