package um.tesoreria.core.hexagonal.auth.infrastructure.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.AutenticadoEndpoint;
import um.tesoreria.core.configuration.security.PublicoEndpoint;
import um.tesoreria.core.hexagonal.auth.application.exception.RefreshTokenException;
import um.tesoreria.core.hexagonal.auth.application.service.AuthService;
import um.tesoreria.core.hexagonal.auth.application.service.RefreshTokenService;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuth;
import um.tesoreria.core.hexagonal.auth.infrastructure.web.dto.ChangePasswordRequest;
import um.tesoreria.core.hexagonal.auth.infrastructure.web.dto.LoginRequest;
import um.tesoreria.core.hexagonal.auth.infrastructure.web.dto.LoginResponse;
import um.tesoreria.core.hexagonal.auth.infrastructure.web.mapper.AuthDtoMapper;
import um.tesoreria.core.security.LoginAttemptService;

import java.time.Duration;

@Slf4j
@RestController
@RequestMapping("/api/tesoreria/core/auth")
@RequiredArgsConstructor
public class AuthController {

    public static final String REFRESH_COOKIE = "refresh_token";
    private static final String REFRESH_PATH = "/api/tesoreria/core/auth";
    private static final String CSRF_HEADER = "X-Refresh-Request";

    private final AuthService authService;
    private final AuthDtoMapper authDtoMapper;
    private final JwtDecoder jwtDecoder;
    private final LoginAttemptService loginAttemptService;
    private final RefreshTokenService refreshTokenService;

    @Value("${app.security.refresh.expiration-days:7}")
    private long refreshExpirationDays = 7;

    @Value("${app.security.cookie.secure:false}")
    private boolean secureCookie = false;

    @PublicoEndpoint
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest,
                                               HttpServletRequest servletRequest) {
        String ip = clientIp(servletRequest);
        if (loginAttemptService.isBlocked(loginRequest.getLogin())) {
            log.warn("SECURITY_EVENT login_blocked login={} ip={}", loginRequest.getLogin(), ip);
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiados intentos fallidos. Intente nuevamente más tarde");
        }
        try {
            UsuarioAuth usuario = authService.login(loginRequest.getLogin(), loginRequest.getPassword());
            loginAttemptService.onSuccess(loginRequest.getLogin());
            LoginResponse response = authDtoMapper.toResponse(usuario);
            String refreshRaw = refreshTokenService.issue(usuario.getUserId(), null, ip,
                    userAgent(servletRequest)).rawToken();
            log.info("SECURITY_EVENT login_ok user_id={} ip={}", usuario.getUserId(), ip);
            return withRefreshCookie(ResponseEntity.ok(), response, refreshRaw);
        } catch (IllegalArgumentException e) {
            loginAttemptService.onFailure(loginRequest.getLogin());
            log.warn("SECURITY_EVENT login_failed login={} ip={}", loginRequest.getLogin(), ip);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @PublicoEndpoint
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            @RequestHeader(value = CSRF_HEADER, required = false) String csrfHeader,
            HttpServletRequest servletRequest) {
        if (!"1".equals(csrfHeader)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Falta cabecera " + CSRF_HEADER);
        }
        String ip = clientIp(servletRequest);
        try {
            RefreshTokenService.RotatedRefreshToken rotated =
                    refreshTokenService.rotate(refreshToken, ip, userAgent(servletRequest));
            UsuarioAuth usuario = authService.findById(rotated.userId());
            if (usuario == null || !usuario.isActivo()) {
                refreshTokenService.revokeAllForUser(rotated.userId());
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario inválido");
            }
            LoginResponse response = authDtoMapper.toResponse(usuario);
            log.info("SECURITY_EVENT refresh_ok user_id={} ip={}", usuario.getUserId(), ip);
            return withRefreshCookie(ResponseEntity.ok(), response, rotated.rawToken());
        } catch (RefreshTokenException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        }
    }

    @PublicoEndpoint
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        refreshTokenService.revokeFamilyByRaw(refreshToken);
        ResponseCookie cleared = cookie("", 0);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .build();
    }

    @AutenticadoEndpoint
    @PostMapping("/change-password")
    public ResponseEntity<LoginResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            HttpServletRequest servletRequest) {
        Long authenticatedUserId = requireSubject(authorization);
        if (request.getUserId() != null && !request.getUserId().equals(authenticatedUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "El token no corresponde al usuario indicado");
        }
        try {
            UsuarioAuth usuario = authService.changePassword(
                    authenticatedUserId,
                    request.getLogin(),
                    request.getCurrentPassword(),
                    request.getNewPassword(),
                    request.getReClaveNueva(),
                    request.getNombre()
            );
            // Cambiar la clave invalida todas las sesiones previas y abre una nueva.
            refreshTokenService.revokeAllForUser(authenticatedUserId);
            String refreshRaw = refreshTokenService.issue(authenticatedUserId, null,
                    clientIp(servletRequest), userAgent(servletRequest)).rawToken();
            LoginResponse response = authDtoMapper.toResponse(usuario);
            log.info("SECURITY_EVENT password_changed user_id={} ip={}",
                    authenticatedUserId, clientIp(servletRequest));
            return withRefreshCookie(ResponseEntity.ok(), response, refreshRaw);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @AutenticadoEndpoint
    @GetMapping("/me/{userId}")
    public ResponseEntity<LoginResponse> getMe(@PathVariable Long userId,
                                               @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
                                               String authorization) {
        Long authenticatedUserId = requireSubject(authorization);
        if (!authenticatedUserId.equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El token no corresponde al usuario");
        }
        try {
            UsuarioAuth usuario = authService.findById(userId);
            LoginResponse response = authDtoMapper.toResponse(usuario);
            // /me no renueva sesiones: sólo devuelve el perfil. El token se emite en login/refresh/change-password.
            response.setToken(null);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private ResponseEntity<LoginResponse> withRefreshCookie(ResponseEntity.BodyBuilder builder,
                                                            LoginResponse body, String rawRefreshToken) {
        ResponseCookie cookie = cookie(rawRefreshToken, Math.multiplyExact(refreshExpirationDays, 86400L));
        return builder.header(HttpHeaders.SET_COOKIE, cookie.toString()).body(body);
    }

    private ResponseCookie cookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path(REFRESH_PATH)
                .maxAge(Duration.ofSeconds(Math.max(0, maxAgeSeconds)))
                .build();
    }

    /**
     * /me y change-password no pueden quedar abiertos a cualquiera. Devuelve el userId del
     * token firmado o responde 401 si falta/es inválido.
     */
    private Long requireSubject(String authorization) {
        Jwt jwt = requireJwt(authorization);
        return Long.valueOf(jwt.getSubject());
    }

    private Jwt requireJwt(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Falta token");
        }
        try {
            Jwt jwt = jwtDecoder.decode(authorization.substring(7));
            Long.valueOf(jwt.getSubject());
            return jwt;
        } catch (JwtException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido");
        }
    }

    private String clientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String userAgent(HttpServletRequest request) {
        return request == null ? null : request.getHeader(HttpHeaders.USER_AGENT);
    }
}
