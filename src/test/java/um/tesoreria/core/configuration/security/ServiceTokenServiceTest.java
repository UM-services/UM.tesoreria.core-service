package um.tesoreria.core.configuration.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ServiceTokenServiceTest {

    private final JwtConfiguration configuration = new JwtConfiguration();

    private TestContext context() {
        var material = configuration.jwtKeyMaterial("", "", "", false);
        JwtEncoder encoder = configuration.jwtEncoder(configuration.jwkSource(material));
        var properties = new ServiceClientProperties();
        var client = new ServiceClientProperties.ServiceClient();
        client.setClientId("tesoreria-core");
        client.setSecret("s3cr3t");
        client.setAudiences(List.of("tesoreria-guarani-service", "tesoreria-facturador-service"));
        client.setAuthorities(List.of("guarani.cursadas.servicio"));
        properties.setServiceClients(List.of(client));
        var service = new ServiceTokenService(encoder, properties);
        ReflectionTestUtils.setField(service, "issuer", "tesoreria-core");
        ReflectionTestUtils.setField(service, "ttlSeconds", 300L);
        return new TestContext(service, material);
    }

    @Test
    void emiteTokenDeServicioConAudienciaScopesYRolesAcotados() {
        var ctx = context();
        var issued = ctx.service().issue("tesoreria-core", "s3cr3t", "tesoreria-guarani-service");
        JwtDecoder decoder = configuration.jwtDecoder(
                ctx.material(), "tesoreria-core", "tesoreria-guarani-service");
        var jwt = decoder.decode(issued.accessToken());

        assertThat(jwt.getSubject()).isEqualTo("svc:tesoreria-core");
        assertThat(jwt.getAudience()).containsExactly("tesoreria-guarani-service");
        assertThat(jwt.getClaimAsStringList("roles")).containsExactly("SERVICE");
        assertThat(jwt.getClaimAsStringList("authorities")).containsExactly("guarani.cursadas.servicio");
        assertThat(issued.expiresIn()).isEqualTo(300);
    }

    @Test
    void rechazaCredencialesInvalidasYAudienciaNoPermitida() {
        var service = context().service();
        assertThatThrownBy(() -> service.issue("tesoreria-core", "mala", "tesoreria-guarani-service"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.UNAUTHORIZED));
        assertThatThrownBy(() -> service.issue("tesoreria-core", "s3cr3t", "tesoreria-otra"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.FORBIDDEN));
    }

    private record TestContext(ServiceTokenService service, JwtConfiguration.JwtKeyMaterial material) {
    }
}
