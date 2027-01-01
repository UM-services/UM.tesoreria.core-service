package um.tesoreria.core.hexagonal.auth.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import um.tesoreria.core.hexagonal.auth.application.exception.RefreshTokenException;
import um.tesoreria.core.hexagonal.auth.domain.model.RefreshToken;
import um.tesoreria.core.hexagonal.auth.domain.ports.out.RefreshTokenRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RefreshTokenServiceTest {

    private FakeRepository repository;
    private RefreshTokenService service;

    @BeforeEach
    void setUp() {
        repository = new FakeRepository();
        service = new RefreshTokenService(repository);
        ReflectionTestUtils.setField(service, "expirationDays", 7L);
    }

    @Test
    void issueGuardaSoloHashYDevuelveTokenCrudo() {
        var issued = service.issue(10L, null, "127.0.0.1", "agent");

        assertThat(issued.rawToken()).isNotBlank();
        assertThat(issued.familyId()).isNotBlank();
        RefreshToken saved = repository.stored.getFirst();
        assertThat(saved.getTokenHash()).isNotEqualTo(issued.rawToken());
        assertThat(saved.getTokenHash()).hasSize(64);
        assertThat(saved.getUserId()).isEqualTo(10L);
        assertThat(saved.getExpiresAt()).isAfter(saved.getCreatedAt());
    }

    @Test
    void rotateRevocaElAnteriorYEmiteUnoNuevoDeLaMismaFamilia() {
        var issued = service.issue(10L, null, null, null);

        var rotated = service.rotate(issued.rawToken(), "ip2", "agent2");

        assertThat(rotated.userId()).isEqualTo(10L);
        assertThat(rotated.familyId()).isEqualTo(issued.familyId());
        assertThat(rotated.rawToken()).isNotEqualTo(issued.rawToken());
        RefreshToken old = repository.findById(issued.tokenId()).orElseThrow();
        assertThat(old.isRevoked()).isTrue();
        assertThat(old.getReplacedByTokenId()).isEqualTo(rotated.tokenId());
        assertThat(old.getLastUsedAt()).isNotNull();
        assertThat(repository.findById(rotated.tokenId())).isPresent();
    }

    @Test
    void reusoDeTokenRotadoRevocaTodaLaFamilia() {
        var first = service.issue(10L, null, null, null);
        var rotated = service.rotate(first.rawToken(), null, null);

        assertThatThrownBy(() -> service.rotate(first.rawToken(), null, null))
                .isInstanceOf(RefreshTokenException.class);

        assertThat(repository.findById(rotated.tokenId()).orElseThrow().isRevoked()).isTrue();
        assertThatThrownBy(() -> service.rotate(rotated.rawToken(), null, null))
                .isInstanceOf(RefreshTokenException.class);
    }

    @Test
    void tokenExpiradoSeRechazaYRevoca() {
        var issued = service.issue(10L, null, null, null);
        RefreshToken saved = repository.findById(issued.tokenId()).orElseThrow();
        saved.setExpiresAt(saved.getCreatedAt().minusMinutes(1));
        repository.save(saved);

        assertThatThrownBy(() -> service.rotate(issued.rawToken(), null, null))
                .isInstanceOf(RefreshTokenException.class)
                .hasMessageContaining("expirado");
        assertThat(repository.findById(issued.tokenId()).orElseThrow().isRevoked()).isTrue();
    }

    @Test
    void logoutRevocaLaFamiliaYRevokeAllForUserRevocaTodasLasSesiones() {
        var a = service.issue(10L, null, null, null);
        var b = service.issue(10L, null, null, null);

        service.revokeFamilyByRaw(a.rawToken());
        assertThat(repository.findById(a.tokenId()).orElseThrow().isRevoked()).isTrue();
        assertThat(repository.findById(b.tokenId()).orElseThrow().isRevoked()).isFalse();

        service.revokeAllForUser(10L);
        assertThat(repository.findById(b.tokenId()).orElseThrow().isRevoked()).isTrue();
    }

    @Test
    void tokenInexistenteSeRechaza() {
        assertThatThrownBy(() -> service.rotate("no-existe", null, null))
                .isInstanceOf(RefreshTokenException.class);
    }

    private static final class FakeRepository implements RefreshTokenRepository {
        private final AtomicLong ids = new AtomicLong();
        private final List<RefreshToken> stored = new ArrayList<>();

        @Override
        public RefreshToken save(RefreshToken token) {
            if (token.getRefreshTokenId() == null) {
                token.setRefreshTokenId(ids.incrementAndGet());
                stored.add(token);
                return token;
            }
            int index = indexOf(token.getRefreshTokenId());
            stored.set(index, token);
            return token;
        }

        @Override
        public Optional<RefreshToken> findByTokenHash(String tokenHash) {
            return stored.stream().filter(t -> t.getTokenHash().equals(tokenHash)).findFirst();
        }

        @Override
        public List<RefreshToken> findAllByFamilyIdAndRevokedAtIsNull(String familyId) {
            return stored.stream()
                    .filter(t -> t.getFamilyId().equals(familyId) && !t.isRevoked())
                    .toList();
        }

        @Override
        public List<RefreshToken> findAllByUserIdAndRevokedAtIsNull(Long userId) {
            return stored.stream()
                    .filter(t -> t.getUserId().equals(userId) && !t.isRevoked())
                    .toList();
        }

        Optional<RefreshToken> findById(Long id) {
            return stored.stream().filter(t -> t.getRefreshTokenId().equals(id)).findFirst();
        }

        private int indexOf(Long id) {
            return stored.stream()
                    .sorted(Comparator.comparing(RefreshToken::getRefreshTokenId))
                    .toList()
                    .stream()
                    .map(t -> t.getRefreshTokenId())
                    .toList()
                    .indexOf(id);
        }
    }
}
