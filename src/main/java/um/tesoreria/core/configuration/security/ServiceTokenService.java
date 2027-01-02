package um.tesoreria.core.configuration.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.ServiceClientProperties.ServiceClient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Emite JWT de servicio de corta duración con audiencia específica y autoridades acotadas.
 *
 * <p>Reemplaza el token interno compartido: cada servicio tiene su propia credencial
 * (client_id/client_secret) y sólo puede pedir tokens para las audiencias configuradas en
 * {@code app.security.service-clients}. Los tokens llevan {@code roles=["SERVICE"]} y las
 * autoridades del cliente (p. ej. {@code guarani.cursadas.servicio}).</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceTokenService {

    private final JwtEncoder jwtEncoder;
    private final ServiceClientProperties properties;

    @Value("${app.jwt.issuer:tesoreria-core}")
    private String issuer;

    @Value("${app.service-token.ttl-seconds:300}")
    private long ttlSeconds;

    public IssuedServiceToken issue(String clientId, String clientSecret, String audience) {
        ServiceClient client = findClient(clientId);
        if (client == null || !secretMatches(clientSecret, client.getSecret())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Credenciales de servicio inválidas");
        }
        return emit(client, audience, true);
    }

    /** Emisión directa interna (p. ej. Feign de core) sin pasar por el endpoint HTTP. */
    public String emitForClient(String clientId, String audience) {
        ServiceClient client = findClient(clientId);
        if (client == null) {
            throw new IllegalStateException("Cliente de servicio no configurado: " + clientId);
        }
        return emit(client, audience, true).accessToken();
    }

    public long ttlSeconds() {
        return ttlSeconds;
    }

    private IssuedServiceToken emit(ServiceClient client, String audience, boolean validateAudience) {
        if (audience == null || audience.isBlank()
                || (validateAudience && (client.getAudiences() == null
                || !client.getAudiences().contains(audience)))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Audiencia no permitida para el cliente de servicio");
        }
        Instant now = Instant.now();
        List<String> authorities = client.getAuthorities() == null
                ? List.of()
                : new ArrayList<>(client.getAuthorities());
        JwtClaimsSet.Builder builder = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .issuedAt(now)
                .notBefore(now)
                .expiresAt(now.plusSeconds(ttlSeconds))
                .id(UUID.randomUUID().toString())
                .subject("svc:" + client.getClientId())
                .claim("client_id", client.getClientId())
                .claim("token_type", "service")
                .claim("roles", List.of("SERVICE"));
        if (!authorities.isEmpty()) {
            builder.claim("authorities", authorities);
            builder.claim("scope", String.join(" ", authorities));
        }
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(SignatureAlgorithm.RS256).build(), builder.build())).getTokenValue();
        return new IssuedServiceToken(token, ttlSeconds);
    }

    private ServiceClient findClient(String clientId) {
        if (clientId == null || clientId.isBlank()) {
            return null;
        }
        return properties.getServiceClients().stream()
                .filter(c -> clientId.equals(c.getClientId()))
                .findFirst()
                .orElse(null);
    }

    private boolean secretMatches(String provided, String configured) {
        if (provided == null || configured == null || configured.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(provided.getBytes(StandardCharsets.UTF_8),
                configured.getBytes(StandardCharsets.UTF_8));
    }

    public record IssuedServiceToken(String accessToken, long expiresIn) {
    }
}
