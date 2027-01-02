package um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import um.tesoreria.core.configuration.security.AutenticadoEndpoint;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.application.exception.PermisoEfectivoException;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.application.service.PermisoEfectivoService;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.infrastructure.web.dto.PermisoEfectivoResponse;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.infrastructure.web.mapper.PermisoEfectivoDtoMapper;

import java.util.Collection;

@RestController
@RequestMapping("/api/tesoreria/core/permisoEfectivo")
@RequiredArgsConstructor
public class PermisoEfectivoController {

    private final PermisoEfectivoService service;
    private final PermisoEfectivoDtoMapper dtoMapper;
    private final JwtDecoder jwtDecoder;

    /** Bundle de claves efectivas del usuario (roles + overrides + bridge legacy). */
    @AutenticadoEndpoint
    @GetMapping("/usuario/{userId}")
    public ResponseEntity<PermisoEfectivoResponse> getPermisosEfectivos(
            @PathVariable Long userId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        Jwt jwt = requireJwt(authorization);
        Long requester = Long.valueOf(jwt.getSubject());
        if (!requester.equals(userId) && !hasAdminRole(jwt)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "El token no corresponde al usuario solicitado");
        }
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(service.getPermisosEfectivos(userId)));
        } catch (PermisoEfectivoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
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

    private boolean hasAdminRole(Jwt jwt) {
        Object roles = jwt.getClaim("roles");
        if (roles instanceof Collection<?> collection) {
            return collection.stream().anyMatch(role -> "ADMIN_TESORERIA".equals(String.valueOf(role)));
        }
        return false;
    }
}
