package um.tesoreria.core.audit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Arma el contexto de auditoría (actor, IP, correlación) y emite el evento REQUEST
 * al terminar la operación, incluso si falló o hizo rollback.
 *
 * <p>El actor se toma de {@code X-User-Id}, que es el header transitorio que ya usa el
 * enforcement de permisos de core hasta que exista JWT. Se marca {@code actor_trust=CLIENT}
 * justamente porque todavía no es verificable.</p>
 */
@Slf4j
@RequiredArgsConstructor
public class AuditRequestFilter extends OncePerRequestFilter {

    private static final Set<String> MUTATING = Set.of("POST", "PUT", "PATCH", "DELETE");

    /**
     * Consultas que usan POST sólo para mandar el filtro en el cuerpo. Si no cambian filas no dejan evento REQUEST;
     * si cambian alguna, se auditan como cualquier escritura. Rutas exactas, cortas y largas: una ruta parecida o con
     * otro verbo se audita.
     */
    private static final Set<String> CONSULTAS_POST = Set.of(
            "/balance/mayor/consulta",
            "/balance/sumasysaldos/consulta",
            "/movimientoConsulta/libroDiario",
            "/movimientoConsulta/movimientos",
            "/movimientoConsulta/noCuadrados",
            "/api/tesoreria/core/balance/mayor/consulta",
            "/api/tesoreria/core/balance/sumasysaldos/consulta",
            "/api/tesoreria/core/movimientoConsulta/libroDiario",
            "/api/tesoreria/core/movimientoConsulta/movimientos",
            "/api/tesoreria/core/movimientoConsulta/noCuadrados");
    private static final String HEADER_REQUEST_ID = "X-Request-Id";
    private static final String HEADER_USER_ID = "X-User-Id";
    private static final String HEADER_USER_ID_LEGACY = "X-Usuario-Id";
    private static final String HEADER_LOGIN = "X-Usuario-Login";
    private static final String HEADER_FORWARDED_FOR = "X-Forwarded-For";

    private final AuditProperties properties;
    private final AuditOutboxWriter writer;
    private final JwtDecoder jwtDecoder;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = path(request);
        return path.startsWith("/actuator")
                || path.equals("/error")
                || path.contains("/search");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Jwt jwt = jwt(request);
        AuditContext.Data data = new AuditContext.Data(
                correlationId(request),
                actorId(request, jwt),
                actorLogin(request, jwt),
                clientIp(request),
                request.getMethod(),
                path(request));
        AuditContext.set(data);

        int status = HttpServletResponse.SC_OK;
        Throwable error = null;
        try {
            filterChain.doFilter(request, response);
            status = response.getStatus() == 0 ? HttpServletResponse.SC_OK : response.getStatus();
        } catch (ServletException | IOException e) {
            error = e;
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            throw e;
        } catch (RuntimeException e) {
            error = e;
            status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            throw e;
        } finally {
            try {
                emitRequestEvent(request, status, error, AuditContext.changes());
            } catch (RuntimeException e) {
                log.warn("No se pudo registrar el evento REQUEST de auditoría: {}", e.getMessage());
            }
            AuditContext.clear();
        }
    }

    private void emitRequestEvent(HttpServletRequest request, int status, Throwable error, int changes) {
        if (properties.getMode() == AuditProperties.Mode.OFF || !properties.isRequestEvents()) {
            return;
        }

        // Se audita toda operación mutante y también cualquier request que haya cambiado la
        // base, aunque el verbo sea GET (hoy hay endpoints de reporte que normalizan datos).
        // Sin esto, una escritura por GET no dejaba ni el actor ni la correlación.
        boolean mutating = MUTATING.contains(request.getMethod().toUpperCase(Locale.ROOT));
        if (!mutating && changes == 0) {
            return;
        }
        // Excepción: consultas por POST que no cambiaron filas. Sólo se puede saber si los eventos de cambio están
        // activos, porque el listener cuenta filas sólo en ese caso; si no, se auditan como cualquier POST.
        if (properties.isChangeEvents() && changes == 0 && "POST".equalsIgnoreCase(request.getMethod())
                && CONSULTAS_POST.contains(path(request))) {
            return;
        }
        // El CHANGE ya describe la operación; el REQUEST sólo agrega ruido. Se conserva
        // cuando no hubo cambios (access puro) o cuando el pedido falló.
        if (properties.isSkipRequestWhenChange() && mutating && changes > 0
                && error == null && status < 400) {
            return;
        }

        String outcome = error != null || status >= 400 ? "ERROR" : "OK";
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("durationMs", System.currentTimeMillis() - AuditContext.startedAtMillis());
        metadata.put("path", path(request));
        if (error != null) {
            metadata.put("error", error.getClass().getSimpleName());
        }

        AuditEventPayload payload = AuditEventPayload.builder()
                .eventId(UUID.randomUUID().toString())
                .occurredAt(OffsetDateTime.now(ZoneOffset.UTC))
                .correlationId(AuditContext.correlationId())
                .service("tesoreria-core")
                .level("REQUEST")
                .operation(operation(request.getMethod()))
                .actorType(AuditContext.actorId() != null ? "USER" : "ANONYMOUS")
                .actorId(AuditContext.actorId())
                .actorLogin(AuditContext.actorLogin())
                .actorTrust("CLIENT")
                .clientIp(AuditContext.clientIp())
                .httpMethod(request.getMethod())
                .endpoint(path(request))
                .outcome(outcome)
                .httpStatus(status)
                .affectedRows(changes)
                .metadata(metadata)
                .build();

        if (properties.getMode() == AuditProperties.Mode.SEND) {
            writer.writeInNewTransaction(List.of(payload));
        } else {
            log.info("auditoría (modo LOG): {} {} -> {} ({} cambios)",
                    request.getMethod(), path(request), status, changes);
        }
    }

    private String correlationId(HttpServletRequest request) {
        String header = header(request, HEADER_REQUEST_ID);
        return header == null || header.isBlank() ? UUID.randomUUID().toString() : header;
    }

    private Long actorId(HttpServletRequest request, Jwt jwt) {
        if (jwt != null && jwt.getSubject() != null) {
            try {
                return Long.valueOf(jwt.getSubject());
            } catch (NumberFormatException e) {
                log.debug("JWT sin subject numérico: {}", jwt.getSubject());
            }
        }
        String header = header(request, HEADER_USER_ID);
        if (header == null || header.isBlank()) {
            header = header(request, HEADER_USER_ID_LEGACY);
        }
        if (header == null || header.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(header.trim());
        } catch (NumberFormatException e) {
            log.debug("Header de usuario inválido: {}", header);
            return null;
        }
    }

    private String actorLogin(HttpServletRequest request, Jwt jwt) {
        if (jwt != null) {
            String login = jwt.getClaimAsString("login");
            if (login != null && !login.isBlank()) {
                return login;
            }
        }
        return header(request, HEADER_LOGIN);
    }

    private Jwt jwt(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        try {
            return jwtDecoder.decode(authorization.substring(7));
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = header(request, HEADER_FORWARDED_FOR);
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String header(HttpServletRequest request, String name) {
        return request.getHeader(name);
    }

    private String path(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String context = request.getContextPath();
        return context == null || context.isEmpty() ? uri : uri.substring(context.length());
    }

    private String operation(String method) {
        return switch (method.toUpperCase(Locale.ROOT)) {
            case "POST" -> "INSERT";
            case "PUT", "PATCH" -> "UPDATE";
            case "DELETE" -> "DELETE";
            default -> "ACCESS";
        };
    }
}
