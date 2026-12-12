package um.tesoreria.core.configuration.security;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.ports.in.GetPermisosEfectivosUseCase;

import java.util.List;

/** Registra el filtro sólo para las escrituras de asociaciones Guaraní/Tesium. */
@Configuration
@RequiredArgsConstructor
public class GuaraniUbicacionSecurityConfiguration {

    private final JwtDecoder jwtDecoder;
    private final GetPermisosEfectivosUseCase getPermisosEfectivosUseCase;

    @Bean
    public FilterRegistrationBean<GuaraniUbicacionAccessFilter> guaraniUbicacionAccessFilter() {
        FilterRegistrationBean<GuaraniUbicacionAccessFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new GuaraniUbicacionAccessFilter(jwtDecoder, getPermisosEfectivosUseCase));
        registration.setUrlPatterns(List.of(
                "/api/tesoreria/core/guaraniUbicacion",
                "/api/tesoreria/core/guaraniUbicacion/*"));
        registration.setOrder(1);
        return registration;
    }
}
