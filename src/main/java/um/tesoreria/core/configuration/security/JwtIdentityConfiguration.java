package um.tesoreria.core.configuration.security;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.oauth2.jwt.JwtDecoder;

/**
 * Registra el filtro que expone la identidad del JWT como {@code X-User-Id} antes de que
 * corran los controllers, el PEP de permisos y el filtro de auditoría.
 */
@Configuration
@RequiredArgsConstructor
public class JwtIdentityConfiguration {

    private final JwtDecoder jwtDecoder;

    @Bean
    public FilterRegistrationBean<JwtIdentityRequestFilter> jwtIdentityRequestFilter() {
        FilterRegistrationBean<JwtIdentityRequestFilter> registration =
                new FilterRegistrationBean<>(new JwtIdentityRequestFilter(jwtDecoder));
        registration.setUrlPatterns(java.util.List.of("/*"));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 5);
        return registration;
    }
}
