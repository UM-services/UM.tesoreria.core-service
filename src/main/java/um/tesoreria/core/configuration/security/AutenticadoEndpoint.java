package um.tesoreria.core.configuration.security;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca un endpoint que sólo exige estar autenticado (sin permiso específico) porque
 * aplica su propia regla de identidad/ownership en el controller. Lo valida el guard de
 * cobertura de seguridad.
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AutenticadoEndpoint {
}
