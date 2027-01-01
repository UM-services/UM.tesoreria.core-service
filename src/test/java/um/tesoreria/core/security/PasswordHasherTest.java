package um.tesoreria.core.security;

import org.apache.commons.codec.digest.DigestUtils;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void encodeGeneraArgon2idYValida() {
        String hash = hasher.encode("ClaveSegura123!");

        assertThat(hash).startsWith("$argon2id$");
        assertThat(hash).contains("m=65536,t=3,p=1");
        assertThat(hasher.matches("ClaveSegura123!", hash)).isTrue();
        assertThat(hasher.matches("otra", hash)).isFalse();
        assertThat(hasher.needsRehash(hash)).isFalse();
        assertThat(hasher.isLegacySha256(hash)).isFalse();
    }

    @Test
    void cadaHashUsaSaltDistinto() {
        String uno = hasher.encode("mismaClave");
        String dos = hasher.encode("mismaClave");

        assertThat(uno).isNotEqualTo(dos);
        assertThat(hasher.matches("mismaClave", uno)).isTrue();
        assertThat(hasher.matches("mismaClave", dos)).isTrue();
    }

    @Test
    void aceptaSha256HistoricoYLoMarcaParaRehash() {
        String legacy = DigestUtils.sha256Hex("claveVieja");

        assertThat(hasher.matches("claveVieja", legacy)).isTrue();
        assertThat(hasher.matches("claveMala", legacy)).isFalse();
        assertThat(hasher.needsRehash(legacy)).isTrue();
        assertThat(hasher.isLegacySha256(legacy)).isTrue();
    }

    @Test
    void rechazaFormatosDebilesComoBcrypt() {
        String bcrypt = "$2a$12$abcdefghijklmnopqrstuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuu";

        assertThat(hasher.matches("clave", bcrypt)).isFalse();
        assertThat(hasher.needsRehash(bcrypt)).isTrue();
    }

    @Test
    void valorInvalidoNoValida() {
        assertThat(hasher.matches("x", "texto-plano")).isFalse();
        assertThat(hasher.matches("x", null)).isFalse();
        assertThat(hasher.matches(null, "$argon2id$hash")).isFalse();
        assertThat(hasher.needsRehash("texto-plano")).isTrue();
    }
}
