package um.tesoreria.core.hexagonal.auth.infrastructure.web.controller;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Publica el JWKS público para que gateway y servicios validen los JWT del core.
 * El endpoint es público a propósito: sólo expone claves públicas.
 */
@RestController
@RequestMapping("/api/tesoreria/core/auth")
@RequiredArgsConstructor
public class JwksController {

    private final RSAKey rsaJwk;

    @GetMapping("/jwks")
    public Map<String, Object> jwks() {
        return new JWKSet(rsaJwk.toPublicJWK()).toJSONObject();
    }
}
