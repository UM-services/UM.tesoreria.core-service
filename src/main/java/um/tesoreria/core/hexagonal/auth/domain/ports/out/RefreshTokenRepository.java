package um.tesoreria.core.hexagonal.auth.domain.ports.out;

import um.tesoreria.core.hexagonal.auth.domain.model.RefreshToken;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository {
    RefreshToken save(RefreshToken token);
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    List<RefreshToken> findAllByFamilyIdAndRevokedAtIsNull(String familyId);
    List<RefreshToken> findAllByUserIdAndRevokedAtIsNull(Long userId);
}
