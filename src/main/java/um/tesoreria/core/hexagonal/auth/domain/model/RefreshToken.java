package um.tesoreria.core.hexagonal.auth.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {
    private Long refreshTokenId;
    private Long userId;
    private String tokenHash;
    private String familyId;
    private OffsetDateTime expiresAt;
    private OffsetDateTime revokedAt;
    private Long replacedByTokenId;
    private OffsetDateTime lastUsedAt;
    private OffsetDateTime createdAt;
    private String createdIp;
    private String userAgent;

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpired(OffsetDateTime now) {
        return expiresAt == null || !expiresAt.isAfter(now);
    }
}
