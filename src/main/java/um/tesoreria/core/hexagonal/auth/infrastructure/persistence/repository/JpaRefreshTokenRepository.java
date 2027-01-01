package um.tesoreria.core.hexagonal.auth.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.auth.infrastructure.persistence.entity.RefreshTokenEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaRefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {
    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);
    List<RefreshTokenEntity> findAllByFamilyIdAndRevokedAtIsNull(String familyId);
    List<RefreshTokenEntity> findAllByUserIdAndRevokedAtIsNull(Long userId);
}
