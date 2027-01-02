package um.tesoreria.core.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptServiceTest {

    @Test
    void bloqueaAlSuperarElMaximoYDesbloqueaAlExito() {
        LoginAttemptService service = new LoginAttemptService(3, 15);

        service.onFailure("usuario");
        service.onFailure("usuario");
        assertThat(service.isBlocked("usuario")).isFalse();
        assertThat(service.remainingAttempts("usuario")).isEqualTo(1);

        service.onFailure("usuario");
        assertThat(service.isBlocked("usuario")).isTrue();
        assertThat(service.isBlocked("USUARIO")).isTrue();
        assertThat(service.isBlocked("otro")).isFalse();

        service.onSuccess("usuario");
        assertThat(service.isBlocked("usuario")).isFalse();
        assertThat(service.remainingAttempts("usuario")).isEqualTo(3);
    }
}
