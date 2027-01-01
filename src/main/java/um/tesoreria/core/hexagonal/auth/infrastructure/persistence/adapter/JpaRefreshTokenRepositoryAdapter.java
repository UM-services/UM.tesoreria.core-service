package um.tesoreria.core.hexagonal.auth.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.auth.domain.model.RefreshToken;
import um.tesoreria.core.hexagonal.auth.domain.ports.out.RefreshTokenRepository;
import um.tesoreria.core.hexagonal.auth.infrastructure.persistence.entity.RefreshTokenEntity;
import um.tesoreria.core.hexagonal.auth.infrastructure.persistence.repository.JpaRefreshTokenRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaRefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final JpaRefreshTokenRepository repository;

    @Override
    @Transactional
    public RefreshToken save(RefreshToken token) {
        RefreshTokenEntity entity = toEntity(token);
        RefreshTokenEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return repository.findByTokenHash(tokenHash).map(this::toDomain);
    }

    @Override
    public List<RefreshToken> findAllByFamilyIdAndRevokedAtIsNull(String familyId) {
        return repository.findAllByFamilyIdAndRevokedAtIsNull(familyId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<RefreshToken> findAllByUserIdAndRevokedAtIsNull(Long userId) {
        return repository.findAllByUserIdAndRevokedAtIsNull(userId).stream()
                .map(this::toDomain)
                .toList();
    }

    private RefreshTokenEntity toEntity(RefreshToken token) {
        return RefreshTokenEntity.builder()
                .refreshTokenId(token.getRefreshTokenId())
                .userId(token.getUserId())
                .tokenHash(token.getTokenHash())
                .familyId(token.getFamilyId())
                .expiresAt(token.getExpiresAt())
                .revokedAt(token.getRevokedAt())
                .replacedByTokenId(token.getReplacedByTokenId())
                .lastUsedAt(token.getLastUsedAt())
                .createdAt(token.getCreatedAt())
                .createdIp(token.getCreatedIp())
                .userAgent(token.getUserAgent())
                .build();
    }

    private RefreshToken toDomain(RefreshTokenEntity entity) {
        return RefreshToken.builder()
                .refreshTokenId(entity.getRefreshTokenId())
                .userId(entity.getUserId())
                .tokenHash(entity.getTokenHash())
                .familyId(entity.getFamilyId())
                .expiresAt(entity.getExpiresAt())
                .revokedAt(entity.getRevokedAt())
                .replacedByTokenId(entity.getReplacedByTokenId())
                .lastUsedAt(entity.getLastUsedAt())
                .createdAt(entity.getCreatedAt())
                .createdIp(entity.getCreatedIp())
                .userAgent(entity.getUserAgent())
                .build();
    }
}
