package um.tesoreria.core.configuration.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuth;
import um.tesoreria.core.hexagonal.dependencias.dependencia.application.service.DependenciaService;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.Dependencia;
import um.tesoreria.core.hexagonal.dependencias.facultad.application.service.FacultadService;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.usuarios.rol.application.service.RolService;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.model.Rol;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model.UsuarioRol;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.ports.in.GetUsuarioRolesByUserIdUseCase;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Emite el JWT de sesión del core con identidad y alcance.
 *
 * <p>Claims: {@code sub} (userId), login, nombre, geograficaId, dependenciaId,
 * facultadId, responsableAcademicaId y roles. Los permisos efectivos no se
 * incluyen: gateway/Guaraní los resuelven contra {@code permisoEfectivo} y los
 * cachean (decisión de arquitectura 2026-12-12).</p>
 */
@Service
@RequiredArgsConstructor
public class JwtTokenService {

    private final JwtEncoder jwtEncoder;
    private final DependenciaService dependenciaService;
    private final FacultadService facultadService;
    private final GetUsuarioRolesByUserIdUseCase getUsuarioRolesByUserIdUseCase;
    private final RolService rolService;

    @Value("${app.jwt.issuer:tesoreria-core}")
    private String issuer;

    @Value("${app.jwt.audience:tesoreria}")
    private String audience;

    @Value("${app.jwt.ttl-seconds:900}")
    private long ttlSeconds;

    public LoginToken generate(UsuarioAuth usuario) {
        Dependencia dependencia = findDependencia(usuario.getDependenciaId());
        Integer facultadId = dependencia != null ? dependencia.getFacultadId() : null;
        Facultad facultad = findFacultad(facultadId);
        Integer responsableAcademicaId = facultad != null ? facultad.getGuaraniResponsableAcademica() : null;
        List<String> roles = findRoles(usuario.getUserId());

        Instant now = Instant.now();
        JwtClaimsSet.Builder builder = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(ttlSeconds))
                .id(java.util.UUID.randomUUID().toString())
                .subject(String.valueOf(usuario.getUserId()));
        // Nimbus rechaza claims con valor null ("value cannot be null"). Los
        // claims de alcance son opcionales: si el usuario no tiene dependencia,
        // facultad o sede, simplemente se omiten.
        addIfNotNull(builder, "login", usuario.getLogin());
        addIfNotNull(builder, "nombre", usuario.getNombre());
        addIfNotNull(builder, "geograficaId", usuario.getGeograficaId());
        addIfNotNull(builder, "dependenciaId", usuario.getDependenciaId());
        addIfNotNull(builder, "facultadId", facultadId);
        addIfNotNull(builder, "responsableAcademicaId", responsableAcademicaId);
        builder.claim("roles", roles);
        JwtClaimsSet claims = builder.build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new LoginToken(token, facultadId, responsableAcademicaId);
    }

    private Dependencia findDependencia(Integer dependenciaId) {
        if (dependenciaId == null) {
            return null;
        }
        try {
            return dependenciaService.findByDependenciaId(dependenciaId);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private Facultad findFacultad(Integer facultadId) {
        if (facultadId == null) {
            return null;
        }
        try {
            return facultadService.findByFacultadId(facultadId);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private List<String> findRoles(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return getUsuarioRolesByUserIdUseCase.getByUserId(userId).stream()
                .map(this::roleName)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private String roleName(UsuarioRol usuarioRol) {
        if (usuarioRol.getRol() != null && usuarioRol.getRol().getNombre() != null) {
            return usuarioRol.getRol().getNombre();
        }
        if (usuarioRol.getRolId() == null) {
            return null;
        }
        return rolService.findById(usuarioRol.getRolId())
                .map(Rol::getNombre)
                .orElse(null);
    }

    private void addIfNotNull(JwtClaimsSet.Builder builder, String name, Object value) {
        if (value != null) {
            builder.claim(name, value);
        }
    }

    public record LoginToken(String token, Integer facultadId, Integer responsableAcademicaId) {
    }
}
