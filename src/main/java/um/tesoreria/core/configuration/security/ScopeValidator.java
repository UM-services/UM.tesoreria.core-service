package um.tesoreria.core.configuration.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.dependencias.dependencia.application.service.DependenciaService;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.Dependencia;
import um.tesoreria.core.hexagonal.usuarios.usuario.application.service.UsuarioService;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.application.service.UsuarioChequeraFacultadService;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.application.service.UsuarioChequeraGeograficaService;

import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Alcance de datos (row-level) por usuario: sede (geográfica) y facultad.
 *
 * <p>Regla: administrador o usuario con {@code geograficaId} central (null/0/1) es global.
 * Para el resto se combinan su {@code geograficaId}, su facultad vía dependencia y las
 * asignaciones explícitas {@code usuario_chequera_geografica}/{@code usuario_chequera_facultad}.
 * Se cachea 60 s por usuario.</p>
 */
@Component
@RequiredArgsConstructor
public class ScopeValidator {

    private final UsuarioService usuarioService;
    private final DependenciaService dependenciaService;
    private final UsuarioChequeraFacultadService usuarioChequeraFacultadService;
    private final UsuarioChequeraGeograficaService usuarioChequeraGeograficaService;

    private final Cache<Long, UserScope> cache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofSeconds(60))
            .maximumSize(10_000)
            .build();

    public UserScope scopeFor(Long userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Falta identidad del usuario para validar alcance");
        }
        return cache.get(userId, this::loadScope);
    }

    public void validarGeografica(Long userId, Integer geograficaId) {
        UserScope scope = scopeFor(userId);
        if (scope.global()) {
            return;
        }
        if (geograficaId == null || !scope.geograficas().contains(geograficaId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No puede operar sobre otra sede");
        }
    }

    public void validarFacultad(Long userId, Integer facultadId) {
        UserScope scope = scopeFor(userId);
        if (scope.global()) {
            return;
        }
        if (facultadId == null || !scope.facultades().contains(facultadId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No puede operar sobre otra facultad");
        }
    }

    private UserScope loadScope(Long userId) {
        Usuario usuario = usuarioService.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Usuario no encontrado"));
        boolean administrador = usuario.getAdministrador() != null && usuario.getAdministrador() == 1;
        boolean central = usuario.getGeograficaId() == null || usuario.getGeograficaId() <= 1;
        boolean global = administrador || central;

        Set<Integer> geograficas = new LinkedHashSet<>();
        if (usuario.getGeograficaId() != null && usuario.getGeograficaId() > 0) {
            geograficas.add(usuario.getGeograficaId());
        }
        try {
            geograficas.addAll(usuarioChequeraGeograficaService.findAllByUserId(userId).stream()
                    .map(a -> a.getGeograficaId())
                    .filter(id -> id != null)
                    .collect(Collectors.toSet()));
        } catch (RuntimeException ignored) {
            // sin asignaciones o servicio no disponible: queda el alcance base
        }

        Set<Integer> facultades = new LinkedHashSet<>();
        try {
            if (usuario.getDependenciaId() != null) {
                Dependencia dependencia = dependenciaService.findByDependenciaId(usuario.getDependenciaId());
                if (dependencia != null && dependencia.getFacultadId() != null) {
                    facultades.add(dependencia.getFacultadId());
                }
            }
        } catch (RuntimeException ignored) {
            // dependencia inexistente: queda sin facultad base
        }
        try {
            facultades.addAll(usuarioChequeraFacultadService.findAllByUserId(userId).stream()
                    .map(a -> a.getFacultadId())
                    .filter(id -> id != null)
                    .collect(Collectors.toSet()));
        } catch (RuntimeException ignored) {
            // sin asignaciones explícitas
        }

        return new UserScope(global, usuario.getGeograficaId(),
                Set.copyOf(geograficas), Set.copyOf(facultades));
    }

    public record UserScope(boolean global,
                            Integer geograficaId,
                            Set<Integer> geograficas,
                            Set<Integer> facultades) {
    }
}
