package um.tesoreria.core.configuration.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Clientes de servicio habilitados para emitir JWT de servicio (configurables por entorno). */
@Data
@Component
@ConfigurationProperties(prefix = "app.security")
public class ServiceClientProperties {

    private List<ServiceClient> serviceClients = new ArrayList<>();

    @Data
    public static class ServiceClient {
        private String clientId;
        private String secret;
        private List<String> audiences = new ArrayList<>();
        private List<String> authorities = new ArrayList<>();
    }
}
