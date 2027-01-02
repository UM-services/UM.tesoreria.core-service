package um.tesoreria.core.configuration.security;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un endpoint como público (sin JWT): debe coincidir con la allowlist de
 * {@link CoreSecurityConfig}. Lo valida el guard de cobertura de seguridad.
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PublicoEndpoint {
}
