package um.tesoreria.core.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

/**
 * Hash y verificación de contraseñas de usuario.
 *
 * <p>Formato nuevo: <b>Argon2id</b> (PHC string {@code $argon2id$v=19$m=65536,t=3,p=1$...}).
 * Parámetros por defecto OWASP+: memoria 64 MiB (65536 KB), 3 iteraciones, paralelismo 1,
 * salt 16 bytes y hash 32 bytes; configurables por {@code app.security.password.argon2.*}.</p>
 *
 * <p>Los hashes históricos SHA-256 hex (64 caracteres) se aceptan sólo para verificar;
 * {@link #needsRehash(String)} indica que deben reemplazarse por Argon2id en el próximo
 * login exitoso. No se aceptan formatos débiles nuevos (BCrypt incluido).</p>
 */
@Component
public class PasswordHasher {

    private static final int ARGON2_SALT_LENGTH = 16;
    private static final int ARGON2_HASH_LENGTH = 32;
    private static final int ARGON2_PARALLELISM = 1;
    private static final int ARGON2_MEMORY_KB = 65536; // 64 MiB
    private static final int ARGON2_ITERATIONS = 3;

    private final Argon2PasswordEncoder argon2;

    @Autowired
    public PasswordHasher(
            @Value("${app.security.password.argon2.salt-length:16}") int saltLength,
            @Value("${app.security.password.argon2.hash-length:32}") int hashLength,
            @Value("${app.security.password.argon2.parallelism:1}") int parallelism,
            @Value("${app.security.password.argon2.memory-kb:65536}") int memoryKb,
            @Value("${app.security.password.argon2.iterations:3}") int iterations) {
        this.argon2 = new Argon2PasswordEncoder(saltLength, hashLength, parallelism, memoryKb, iterations);
    }

    /** Constructor para tests unitarios con los parámetros por defecto. */
    public PasswordHasher() {
        this(ARGON2_SALT_LENGTH, ARGON2_HASH_LENGTH, ARGON2_PARALLELISM, ARGON2_MEMORY_KB, ARGON2_ITERATIONS);
    }

    public String encode(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }
        return argon2.encode(rawPassword);
    }

    public boolean matches(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        String stored = storedHash.trim();
        if (isArgon2id(stored)) {
            try {
                return argon2.matches(rawPassword, stored);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        if (isLegacySha256(stored)) {
            byte[] expected = stored.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
            byte[] actual = sha256Hex(rawPassword).getBytes(StandardCharsets.UTF_8);
            return MessageDigest.isEqual(expected, actual);
        }
        return false;
    }

    /**
     * true si el hash almacenado no usa Argon2id con (al menos) los parámetros actuales y
     * conviene rehashearlo al autenticar.
     */
    public boolean needsRehash(String storedHash) {
        if (storedHash == null) {
            return true;
        }
        String stored = storedHash.trim();
        if (!isArgon2id(stored)) {
            return true;
        }
        try {
            return argon2.upgradeEncoding(stored);
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    public boolean isLegacySha256(String storedHash) {
        return storedHash != null && storedHash.trim().matches("(?i)[0-9a-f]{64}");
    }

    private boolean isArgon2id(String stored) {
        return stored.startsWith("$argon2id$");
    }

    private String sha256Hex(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}
