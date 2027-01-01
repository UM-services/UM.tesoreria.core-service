package um.tesoreria.core.configuration.security;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.in.GetPermisosEfectivosUseCase;

/**
 * Registra el PEP de permisos y el validador de alcance (sede/facultad) cuando la
 * seguridad está encendida. No existe toggle de enforcement.
 */
@Configuration
@ConditionalOnProperty(name = "app.security.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class PermissionWebConfig implements WebMvcConfigurer {

    private final GetPermisosEfectivosUseCase getPermisosEfectivosUseCase;
    private final ScopeValidator scopeValidator;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new RequierePermisoInterceptor(getPermisosEfectivosUseCase)).order(1);
        registry.addInterceptor(new ScopeEnforcementInterceptor(scopeValidator)).order(2);
    }
}
