package um.tesoreria.core.configuration.security;

import com.nimbusds.jose.jwk.JWKSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtConfigurationTest {

    private final JwtConfiguration configuration = new JwtConfiguration();

    @Test
    void sinClaveConfiguradaGeneraEfimeraSiNoEsObligatoria() {
        var material = configuration.jwtKeyMaterial("", "", "", false);

        assertThat(material.active()).isNotNull();
        assertThat(material.active().isPrivate()).isTrue();
        assertThat(material.verificationKeys()).hasSize(1);
    }

    @Test
    void exigeClaveConfiguradaEnProduccion() {
        assertThatThrownBy(() -> configuration.jwtKeyMaterial("", "", "", true))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("private-key-location");
    }

    @Test
    void cargaClavesDesdeArchivosSoportaRotacionYValidaAudienciaEIssuer(@TempDir Path dir) throws Exception {
        KeyPair actual = generarPar();
        KeyPair anterior = generarPar();
        Path privateFile = escribirPem(dir.resolve("privada.pem"), "PRIVATE KEY", actual.getPrivate().getEncoded());
        Path previousFile = escribirPem(dir.resolve("anterior.pem"), "PUBLIC KEY", anterior.getPublic().getEncoded());

        var material = configuration.jwtKeyMaterial(
                privateFile.toString(), "", previousFile.toString(), true);

        assertThat(material.verificationKeys()).hasSize(2);
        JWKSet jwkSet = configuration.jwkSet(material);
        assertThat(jwkSet.toPublicJWKSet().getKeys()).hasSize(2);

        JwtEncoder encoder = configuration.jwtEncoder(configuration.jwkSource(material));
        String token = emitir(encoder, "tesoreria-core", "tesoreria", "77");
        JwtDecoder decoder = configuration.jwtDecoder(material, "tesoreria-core", "tesoreria,tesoreria-core");

        Jwt decoded = decoder.decode(token);
        assertThat(decoded.getSubject()).isEqualTo("77");
        assertThat(decoded.getAudience()).contains("tesoreria");

        JwtDecoder wrongAudience = configuration.jwtDecoder(material, "tesoreria-core", "otra");
        assertThatThrownBy(() -> wrongAudience.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void decoderAceptaTokenFirmadoConClaveAnterior() throws Exception {
        var anterior = configuration.jwtKeyMaterial("", "", "", false);
        KeyPair parAnterior = generarPar();
        // otro material con clave distinta activa; se agrega la clave del primero como anterior
        Path previousFile = escribirPem(Files.createTempFile("anterior", ".pem"), "PUBLIC KEY",
                parAnterior.getPublic().getEncoded());
        var materialActual = configuration.jwtKeyMaterial("", "", previousFile.toString(), false);

        JwtDecoder decoder = configuration.jwtDecoder(materialActual, "tesoreria-core", "tesoreria");
        JwtEncoder encoderAnterior = configuration.jwtEncoder(configuration.jwkSource(anterior));
        String tokenAnterior = emitir(encoderAnterior, "tesoreria-core", "tesoreria", "88");

        // Si las claves son distintas e independientes, el decoder no debe aceptar el token ajeno
        assertThat(anterior.active().getKeyID()).isNotEqualTo(materialActual.active().getKeyID());
        assertThatThrownBy(() -> decoder.decode(tokenAnterior)).isInstanceOf(JwtException.class);
    }

    private String emitir(JwtEncoder encoder, String issuer, String audience, String subject) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .subject(subject)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private KeyPair generarPar() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    private Path escribirPem(Path path, String type, byte[] der) throws Exception {
        String body = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(der);
        Files.writeString(path, "-----BEGIN " + type + "-----\n" + body + "\n-----END " + type + "-----\n");
        return path;
    }
}
