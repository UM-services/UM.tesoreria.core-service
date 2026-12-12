package um.tesoreria.core.client.tesoreria.guarani;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * Cliente interno core → Guaraní para el cálculo de arancel.
 * Siempre usa el token de servicio: el endpoint de Guaraní no se expone a usuarios.
 */
@FeignClient(name = "tesoreria-guarani-service", contextId = "guaraniArancelClient",
        path = "/api/tesoreria/guarani/arancel",
        configuration = GuaraniArancelClient.Config.class)
public interface GuaraniArancelClient {

    @PostMapping("/input")
    ArancelInputResponse getInput(@RequestBody ArancelInputRequest request);

    class Config {
        @Bean
        public RequestInterceptor guaraniArancelInternalToken(
                @Value("${app.security.internal-token:}") String internalToken) {
            return template -> {
                if (StringUtils.hasText(internalToken)) {
                    template.header("X-Internal-Token", internalToken);
                }
            };
        }
    }

    record ArancelInputRequest(String documento, Integer anioAcademico,
                               Integer responsableAcademicaId, Integer ubicacionId,
                               Integer planVersion) {
    }

    record ArancelMateriaResponse(String materiaId, String nombre, Integer anioPlan, String periodo) {
    }

    record ArancelInputResponse(Integer alumno, Integer persona, String documento,
                                Integer planVersion, Integer anioAcademico,
                                List<ArancelMateriaResponse> materias,
                                List<ArancelMateriaResponse> planMaterias,
                                List<String> advertencias) {
    }
}
