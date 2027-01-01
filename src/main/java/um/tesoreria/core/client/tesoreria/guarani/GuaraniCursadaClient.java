package um.tesoreria.core.client.tesoreria.guarani;

import feign.RequestInterceptor;
import um.tesoreria.core.configuration.security.ServiceTokenService;
import org.springframework.util.StringUtils;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@FeignClient(name = "tesoreria-guarani-service", contextId = "guaraniCursadaClient",
        path = "/api/tesoreria/guarani/cursada",
        configuration = GuaraniCursadaClient.GuaraniFeignConfig.class)
public interface GuaraniCursadaClient {

    @GetMapping("/documento/{nroDocumento}/anioAcademico/{anioAcademico}")
    List<CursadaGuaraniResponse> findByDocumentoAndAnioAcademico(
            @PathVariable("nroDocumento") String nroDocumento,
            @PathVariable("anioAcademico") Integer anioAcademico);

    /**
     * Propaga el JWT del usuario que originó la consulta; si no hay request de
     * usuario (job), usa el token de servicio compartido.
     */
    class GuaraniFeignConfig {

        @Bean
        public RequestInterceptor guaraniRequestInterceptor(ServiceTokenService serviceTokenService) {
            return template -> {
                RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
                if (attributes instanceof ServletRequestAttributes servletRequest) {
                    String authorization = servletRequest.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                    if (StringUtils.hasText(authorization)) {
                        template.header(HttpHeaders.AUTHORIZATION, authorization);
                        return;
                    }
                }
                String token = serviceTokenService.emitForClient("tesoreria-core", "tesoreria-guarani-service");
                template.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
            };
        }
    }
}
