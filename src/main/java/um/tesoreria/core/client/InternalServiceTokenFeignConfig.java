package um.tesoreria.core.client;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import um.tesoreria.core.configuration.security.ServiceTokenService;

import java.util.Map;

/**
 * JWT de servicio (corta duración, audiencia del destino) para clientes Feign de core
 * hacia facturador / mercadopago. Reemplaza el token interno compartido (S5).
 */
public class InternalServiceTokenFeignConfig {

    private static final Map<String, String> AUDIENCES = Map.of(
            "tesoreria-facturador-service", "tesoreria-facturador-service",
            "tesoreria-mercadopago-service", "tesoreria-mercadopago-service");

    @Bean
    public RequestInterceptor internalServiceTokenInterceptor(ServiceTokenService serviceTokenService) {
        return template -> {
            if (template.headers().containsKey("Authorization")) {
                return;
            }
            String target = template.feignTarget() == null ? null : template.feignTarget().name();
            String audience = target == null ? null : AUDIENCES.get(target);
            if (audience != null) {
                String token = serviceTokenService.emitForClient("tesoreria-core", audience);
                template.header("Authorization", "Bearer " + token);
            }
        };
    }
}
