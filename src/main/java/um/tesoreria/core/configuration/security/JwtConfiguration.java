package um.tesoreria.core.configuration.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Claves y encoder/decoder JWT del core.
 *
 * <p><b>Producción:</b> configurar el par RSA por archivo/secret
 * ({@code app.jwt.private-key-location}, opcional {@code public-key-location}) y, para
 * rotación, las claves públicas anteriores en
 * {@code app.jwt.previous-public-key-locations} (lista separada por comas). El JWKS publica
 * la clave activa y las anteriores; los tokens nuevos se firman sólo con la activa.
 * El {@code kid} se deriva del thumbprint RFC 7638 de la clave pública.</p>
 *
 * <p><b>Local/test:</b> si no hay archivo configurado y
 * {@code app.jwt.require-configured-key=false}, se genera un par efímero al arrancar (se
 * pierde al reiniciar y no sirve para múltiples instancias). En producción debe ponerse
 * {@code APP_JWT_REQUIRE_CONFIGURED_KEY=true} para que el servicio no arranque sin clave.</p>
 */
@Slf4j
@Configuration
public class JwtConfiguration {

    private static final Pattern PEM_HEADER_FOOTER =
            Pattern.compile("-----BEGIN .*?-----|-----END .*?-----");

    @Bean
    public JwtKeyMaterial jwtKeyMaterial(
            @Value("${app.jwt.private-key-location:${APP_JWT_PRIVATE_KEY_LOCATION:}}") String privateKeyLocation,
            @Value("${app.jwt.public-key-location:${APP_JWT_PUBLIC_KEY_LOCATION:}}") String publicKeyLocation,
            @Value("${app.jwt.previous-public-key-locations:${APP_JWT_PREVIOUS_PUBLIC_KEY_LOCATIONS:}}")
            String previousPublicKeyLocations,
            @Value("${app.jwt.require-configured-key:${APP_JWT_REQUIRE_CONFIGURED_KEY:false}}")
            boolean requireConfiguredKey) {
        ResourceLoader resourceLoader = new DefaultResourceLoader();
        RSAPrivateKey privateKey;
        RSAPublicKey publicKey;

        if (privateKeyLocation != null && !privateKeyLocation.isBlank()) {
            privateKey = readPrivateKey(privateKeyLocation, resourceLoader);
            publicKey = (publicKeyLocation != null && !publicKeyLocation.isBlank())
                    ? readPublicKey(publicKeyLocation, resourceLoader)
                    : derivePublicKey(privateKey);
        } else {
            if (requireConfiguredKey) {
                throw new IllegalStateException(
                        "app.jwt.private-key-location no configurada y require-configured-key=true");
            }
            KeyPair generated = generateEphemeralKeyPair();
            privateKey = (RSAPrivateKey) generated.getPrivate();
            publicKey = (RSAPublicKey) generated.getPublic();
            log.warn("JWT RSA efímero generado en memoria: configurar APP_JWT_PRIVATE_KEY_LOCATION "
                    + "en producción (los tokens se invalidan al reiniciar y no se comparten entre instancias)");
        }

        RSAKey active = rsaKey(publicKey, privateKey);
        List<RSAKey> verification = new ArrayList<>();
        verification.add(active);
        if (previousPublicKeyLocations != null && !previousPublicKeyLocations.isBlank()) {
            for (String location : previousPublicKeyLocations.split(",")) {
                String clean = location.trim();
                if (clean.isEmpty()) {
                    continue;
                }
                RSAPublicKey previous = readPublicKey(clean, resourceLoader);
                RSAKey previousKey = rsaKey(previous, null);
                if (previousKey.getKeyID().equals(active.getKeyID())) {
                    continue;
                }
                verification.add(previousKey);
            }
        }
        return new JwtKeyMaterial(active, List.copyOf(verification));
    }

    @Bean
    public JWKSet jwkSet(JwtKeyMaterial material) {
        return new JWKSet(new ArrayList<>(material.verificationKeys()));
    }

    @Bean
    public JWKSource<SecurityContext> jwkSource(JwtKeyMaterial material) {
        return new ImmutableJWKSet<>(new JWKSet(material.active()));
    }

    @Bean
    public JwtEncoder jwtEncoder(JWKSource<SecurityContext> jwkSource) {
        return new NimbusJwtEncoder(jwkSource);
    }

    /**
     * Decoder local para que la auditoría atribuya el actor sin confiar en headers y para
     * que el filtro de identidad resuelva el usuario desde el JWT. Valida emisor,
     * audiencia y vigencia; prueba la clave activa y las anteriores (rotación).
     */
    @Bean
    public JwtDecoder jwtDecoder(JwtKeyMaterial material,
                                 @Value("${app.jwt.issuer:tesoreria-core}") String issuer,
                                 @Value("${app.jwt.audiences:${app.jwt.audience:tesoreria},tesoreria-core}") String audiences) {
        List<JwtDecoder> decoders = new ArrayList<>();
        for (RSAKey key : material.verificationKeys()) {
            try {
                NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(key.toRSAPublicKey()).build();
                OAuth2TokenValidator<Jwt> validator = new DelegatingOAuth2TokenValidator<>(
                        JwtValidators.createDefaultWithIssuer(issuer),
                        new AudienceValidator(audiences));
                decoder.setJwtValidator(validator);
                decoders.add(decoder);
            } catch (Exception e) {
                throw new IllegalStateException("No se pudo construir el decoder JWT", e);
            }
        }
        return new RotatingJwtDecoder(decoders);
    }

    private RSAKey rsaKey(RSAPublicKey publicKey, RSAPrivateKey privateKey) {
        try {
            RSAKey publicOnly = new RSAKey.Builder(publicKey).build();
            String kid = publicOnly.computeThumbprint().toString();
            RSAKey.Builder builder = new RSAKey.Builder(publicKey).keyID(kid);
            if (privateKey != null) {
                builder.privateKey(privateKey);
            }
            return builder.build();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo construir la clave RSA/JWK", e);
        }
    }

    private KeyPair generateEphemeralKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el par RSA efímero", e);
        }
    }

    private String readLocation(String location, ResourceLoader resourceLoader) {
        String trimmed = location.trim();
        try {
            if (trimmed.startsWith("file:") || trimmed.startsWith("classpath:")) {
                Resource resource = resourceLoader.getResource(trimmed);
                try (var in = resource.getInputStream()) {
                    return new String(in.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
            Path path = Path.of(trimmed);
            if (Files.exists(path)) {
                return Files.readString(path, StandardCharsets.UTF_8);
            }
            Resource resource = resourceLoader.getResource("classpath:" + trimmed);
            try (var in = resource.getInputStream()) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la clave JWT desde " + location, e);
        }
    }

    private RSAPrivateKey readPrivateKey(String location, ResourceLoader resourceLoader) {
        try {
            byte[] der = decodePem(readLocation(location, resourceLoader));
            return (RSAPrivateKey) KeyFactory.getInstance("RSA")
                    .generatePrivate(new PKCS8EncodedKeySpec(der));
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Clave privada JWT inválida en " + location, e);
        }
    }

    private RSAPublicKey readPublicKey(String location, ResourceLoader resourceLoader) {
        String pem = readLocation(location, resourceLoader);
        try {
            if (pem.contains("PRIVATE KEY")) {
                byte[] der = decodePem(pem);
                RSAPrivateKey privateKey = (RSAPrivateKey) KeyFactory.getInstance("RSA")
                        .generatePrivate(new PKCS8EncodedKeySpec(der));
                return derivePublicKey(privateKey);
            }
            byte[] der = decodePem(pem);
            return (RSAPublicKey) KeyFactory.getInstance("RSA")
                    .generatePublic(new X509EncodedKeySpec(der));
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Clave pública JWT inválida en " + location, e);
        }
    }

    private RSAPublicKey derivePublicKey(RSAPrivateKey privateKey) {
        if (!(privateKey instanceof RSAPrivateCrtKey crt)) {
            throw new IllegalStateException(
                    "La clave privada RSA debe ser CRT para derivar la pública; configurar public-key-location");
        }
        try {
            return (RSAPublicKey) KeyFactory.getInstance("RSA")
                    .generatePublic(new RSAPublicKeySpec(crt.getModulus(), crt.getPublicExponent()));
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo derivar la clave pública RSA", e);
        }
    }

    private byte[] decodePem(String pem) {
        String clean = PEM_HEADER_FOOTER.matcher(pem).replaceAll("")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(clean);
    }

    public record JwtKeyMaterial(RSAKey active, List<RSAKey> verificationKeys) {
    }

    /** Exige que el claim {@code aud} contenga la audiencia configurada. */
    public static class AudienceValidator implements OAuth2TokenValidator<Jwt> {
        private final List<String> allowed;

        public AudienceValidator(String audiences) {
            this.allowed = List.of(audiences.split(",")).stream()
                    .map(String::trim)
                    .filter(a -> !a.isEmpty())
                    .toList();
        }

        @Override
        public OAuth2TokenValidatorResult validate(Jwt token) {
            List<String> tokenAudiences = token.getAudience();
            if (tokenAudiences != null && tokenAudiences.stream().anyMatch(allowed::contains)) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "La audiencia del token no es válida", null));
        }
    }

    private static final class RotatingJwtDecoder implements JwtDecoder {
        private final List<JwtDecoder> decoders;

        private RotatingJwtDecoder(List<JwtDecoder> decoders) {
            this.decoders = List.copyOf(decoders);
        }

        @Override
        public Jwt decode(String token) throws JwtException {
            JwtException last = null;
            for (JwtDecoder decoder : decoders) {
                try {
                    return decoder.decode(token);
                } catch (JwtException e) {
                    last = e;
                }
            }
            if (last != null) {
                throw last;
            }
            throw new BadJwtException("No hay claves configuradas para validar el token");
        }
    }
}
