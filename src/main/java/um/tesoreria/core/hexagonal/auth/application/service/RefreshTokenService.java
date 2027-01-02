package um.tesoreria.core.hexagonal.auth.application.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.auth.application.exception.RefreshTokenException;
import um.tesoreria.core.hexagonal.auth.domain.model.RefreshToken;
import um.tesoreria.core.hexagonal.auth.domain.ports.out.RefreshTokenRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

/**
 * Sesiones con refresh token opaco y rotación de un solo uso.
 *
 * <p>Se guarda sólo el hash SHA-256 del token; el valor crudo nunca se persiste. Cada login
 * abre una familia de tokens; rotar invalida el anterior y emite uno nuevo. Si se presenta
 * un token ya rotado (reuso), se revoca toda la familia (posible robo). Logout o cambio de
 * contraseña revocan la familia / todas las sesiones del usuario.</p>
 */
@Slf4j
@Service
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenRepository repository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.security.refresh.expiration-days:7}")
    private long expirationDays;

    public RefreshTokenService(RefreshTokenRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public IssuedRefreshToken issue(Long userId, String familyId, String ip, String userAgent) {
        if (userId == null) {
            throw new RefreshTokenException("Usuario inválido");
        }
        OffsetDateTime now = OffsetDateTime.now();
        String rawToken = generateRawToken();
        String family = (familyId == null || familyId.isBlank()) ? UUID.randomUUID().toString() : familyId;
        RefreshToken saved = repository.save(RefreshToken.builder()
                .userId(userId)
                .tokenHash(hash(rawToken))
                .familyId(family)
                .expiresAt(now.plusDays(expirationDays))
                .createdAt(now)
                .createdIp(limit(ip, 64))
                .userAgent(limit(userAgent, 255))
                .build());
        return new IssuedRefreshToken(saved.getRefreshTokenId(), family, rawToken, saved.getExpiresAt());
    }

    @Transactional
    public RotatedRefreshToken rotate(String rawToken, String ip, String userAgent) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new RefreshTokenException("Refresh token faltante");
        }
        OffsetDateTime now = OffsetDateTime.now();
        RefreshToken current = repository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new RefreshTokenException("Refresh token inválido"));

        if (current.isRevoked()) {
            if (current.getReplacedByTokenId() != null) {
                // Reuso de un token ya rotado: se revoca toda la familia.
                log.warn("SECURITY_EVENT refresh_token_reuse user_id={} family={}", current.getUserId(), current.getFamilyId());
                revokeFamilyActive(current.getFamilyId(), now);
            }
            throw new RefreshTokenException("Refresh token revocado");
        }
        if (current.isExpired(now)) {
            current.setRevokedAt(now);
            repository.save(current);
            throw new RefreshTokenException("Refresh token expirado");
        }

        IssuedRefreshToken next = issue(current.getUserId(), current.getFamilyId(), ip, userAgent);
        current.setRevokedAt(now);
        current.setLastUsedAt(now);
        current.setReplacedByTokenId(next.tokenId());
        repository.save(current);
        return new RotatedRefreshToken(current.getUserId(), next.tokenId(), next.familyId(), next.rawToken(), next.expiresAt());
    }

    @Transactional
    public void revokeFamilyByRaw(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        repository.findByTokenHash(hash(rawToken)).ifPresent(token ->
                revokeFamilyActive(token.getFamilyId(), OffsetDateTime.now()));
    }

    @Transactional
    public void revokeAllForUser(Long userId) {
        if (userId == null) {
            return;
        }
        OffsetDateTime now = OffsetDateTime.now();
        List<RefreshToken> active = repository.findAllByUserIdAndRevokedAtIsNull(userId);
        for (RefreshToken token : active) {
            token.setRevokedAt(now);
            repository.save(token);
        }
    }

    public long expirationDays() {
        return expirationDays;
    }

    private void revokeFamilyActive(String familyId, OffsetDateTime now) {
        for (RefreshToken token : repository.findAllByFamilyIdAndRevokedAtIsNull(familyId)) {
            token.setRevokedAt(now);
            repository.save(token);
        }
    }

    private String generateRawToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    private String limit(String value, int max) {
        if (value == null) {
            return null;
        }
        String clean = value.trim();
        return clean.length() <= max ? clean : clean.substring(0, max);
    }

    public record IssuedRefreshToken(Long tokenId, String familyId, String rawToken, OffsetDateTime expiresAt) {
    }

    public record RotatedRefreshToken(Long userId, Long tokenId, String familyId, String rawToken, OffsetDateTime expiresAt) {
    }
}
