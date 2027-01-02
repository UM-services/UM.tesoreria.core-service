package um.tesoreria.core.hexagonal.auth.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.auth.application.exception.RefreshTokenException;
import um.tesoreria.core.hexagonal.auth.application.service.AuthService;
import um.tesoreria.core.hexagonal.auth.application.service.RefreshTokenService;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuth;
import um.tesoreria.core.hexagonal.auth.infrastructure.web.dto.ChangePasswordRequest;
import um.tesoreria.core.hexagonal.auth.infrastructure.web.dto.LoginRequest;
import um.tesoreria.core.hexagonal.auth.infrastructure.web.dto.LoginResponse;
import um.tesoreria.core.hexagonal.auth.infrastructure.web.mapper.AuthDtoMapper;
import um.tesoreria.core.security.LoginAttemptService;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private AuthDtoMapper authDtoMapper;

    @Mock
    private JwtDecoder jwtDecoder;

    @Mock
    private LoginAttemptService loginAttemptService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthController controller;

    @Test
    void login_successful_setsRefreshCookie() {
        LoginRequest req = new LoginRequest("test", "pass");
        UsuarioAuth user = usuario(1L, "test");
        LoginResponse resp = LoginResponse.builder().userId(1L).login("test").token("jwt").build();
        MockHttpServletRequest servlet = new MockHttpServletRequest();
        servlet.addHeader("User-Agent", "test-agent");

        when(loginAttemptService.isBlocked("test")).thenReturn(false);
        when(authService.login("test", "pass")).thenReturn(user);
        when(authDtoMapper.toResponse(user)).thenReturn(resp);
        when(refreshTokenService.issue(org.mockito.ArgumentMatchers.eq(1L),
                org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.eq("test-agent")))
                .thenReturn(new RefreshTokenService.IssuedRefreshToken(9L, "fam", "raw-refresh", OffsetDateTime.now()));

        ResponseEntity<LoginResponse> response = controller.login(req, servlet);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(resp);
        String setCookie = response.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertThat(setCookie).contains("refresh_token=raw-refresh").contains("HttpOnly")
                .contains("SameSite=Strict").contains("Path=/api/tesoreria/core/auth");
        verify(loginAttemptService).onSuccess("test");
    }

    @Test
    void login_blocked_returnsTooManyRequests() {
        LoginRequest req = new LoginRequest("test", "pass");
        when(loginAttemptService.isBlocked("test")).thenReturn(true);

        assertThatThrownBy(() -> controller.login(req, new MockHttpServletRequest()))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.TOO_MANY_REQUESTS);
    }

    @Test
    void login_wrongCredentials_registersFailure() {
        LoginRequest req = new LoginRequest("test", "wrong");
        when(loginAttemptService.isBlocked("test")).thenReturn(false);
        when(authService.login("test", "wrong")).thenThrow(new IllegalArgumentException("ERROR: Usuario NO Válido"));

        assertThatThrownBy(() -> controller.login(req, new MockHttpServletRequest()))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.UNAUTHORIZED);
        verify(loginAttemptService).onFailure("test");
    }

    @Test
    void refresh_successful_rotatesCookieAndToken() {
        UsuarioAuth user = usuario(1L, "test");
        LoginResponse resp = LoginResponse.builder().userId(1L).login("test").token("jwt2").build();
        when(refreshTokenService.rotate(org.mockito.ArgumentMatchers.eq("raw-1"),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(new RefreshTokenService.RotatedRefreshToken(1L, 2L, "fam", "raw-2", OffsetDateTime.now()));
        when(authService.findById(1L)).thenReturn(user);
        when(authDtoMapper.toResponse(user)).thenReturn(resp);

        ResponseEntity<LoginResponse> response =
                controller.refresh("raw-1", "1", new MockHttpServletRequest());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getToken()).isEqualTo("jwt2");
        assertThat(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE)).contains("refresh_token=raw-2");
    }

    @Test
    void refresh_withoutCsrfHeader_returnsForbidden() {
        assertThatThrownBy(() -> controller.refresh("raw-1", null, new MockHttpServletRequest()))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.FORBIDDEN);
    }

    @Test
    void refresh_withoutCookie_returnsUnauthorized() {
        when(refreshTokenService.rotate(org.mockito.ArgumentMatchers.isNull(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()))
                .thenThrow(new RefreshTokenException("Refresh token faltante"));

        assertThatThrownBy(() -> controller.refresh(null, "1", new MockHttpServletRequest()))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.UNAUTHORIZED);
    }

    @Test
    void logout_revokesFamilyAndClearsCookie() {
        ResponseEntity<Void> response = controller.logout("raw-1");

        verify(refreshTokenService).revokeFamilyByRaw("raw-1");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE))
                .contains("refresh_token=").contains("Max-Age=0");
    }

    @Test
    void changePassword_successful_revokesSessionsAndIssuesNewRefresh() {
        ChangePasswordRequest req = ChangePasswordRequest.builder()
                .userId(1L)
                .login("test")
                .currentPassword("old")
                .newPassword("new")
                .reClaveNueva("new")
                .nombre("Test")
                .build();
        UsuarioAuth user = usuario(1L, "test");
        LoginResponse resp = LoginResponse.builder().userId(1L).login("test").nombre("Test").token("jwt").build();

        when(jwtDecoder.decode("token")).thenReturn(jwtOf("1"));
        when(authService.changePassword(1L, "test", "old", "new", "new", "Test")).thenReturn(user);
        when(authDtoMapper.toResponse(user)).thenReturn(resp);
        when(refreshTokenService.issue(eq(1L), eq(null), any(), any()))
                .thenReturn(new RefreshTokenService.IssuedRefreshToken(2L, "fam2", "raw-new", OffsetDateTime.now()));

        ResponseEntity<LoginResponse> response =
                controller.changePassword(req, "Bearer token", new MockHttpServletRequest());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(resp);
        verify(refreshTokenService).revokeAllForUser(1L);
        assertThat(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE)).contains("refresh_token=raw-new");
    }

    @Test
    void changePassword_withoutToken_throwsUnauthorized() {
        ChangePasswordRequest req = ChangePasswordRequest.builder()
                .userId(1L)
                .currentPassword("old")
                .newPassword("new")
                .reClaveNueva("new")
                .build();

        assertThatThrownBy(() -> controller.changePassword(req, null, new MockHttpServletRequest()))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.UNAUTHORIZED);
    }

    @Test
    void changePassword_withOtherUserToken_throwsForbidden() {
        ChangePasswordRequest req = ChangePasswordRequest.builder()
                .userId(2L)
                .currentPassword("old")
                .newPassword("new")
                .reClaveNueva("new")
                .build();
        when(jwtDecoder.decode("token")).thenReturn(jwtOf("1"));

        assertThatThrownBy(() -> controller.changePassword(req, "Bearer token", new MockHttpServletRequest()))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.FORBIDDEN);
    }

    @Test
    void changePassword_whenIllegalArgument_throwsBadRequest() {
        ChangePasswordRequest req = ChangePasswordRequest.builder()
                .userId(1L)
                .currentPassword("old")
                .newPassword("new")
                .reClaveNueva("different")
                .build();
        when(jwtDecoder.decode("token")).thenReturn(jwtOf("1"));
        when(authService.changePassword(1L, null, "old", "new", "different", null))
                .thenThrow(new IllegalArgumentException("ERROR: Claves NO Coinciden"));

        assertThatThrownBy(() -> controller.changePassword(req, "Bearer token", new MockHttpServletRequest()))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.BAD_REQUEST);
    }

    @Test
    void getMe_successful() {
        UsuarioAuth user = usuario(1L, "testUser");
        LoginResponse resp = LoginResponse.builder().userId(1L).login("testUser").build();

        when(authService.findById(1L)).thenReturn(user);
        when(authDtoMapper.toResponse(user)).thenReturn(resp);
        when(jwtDecoder.decode("token")).thenReturn(jwtOf("1"));

        ResponseEntity<LoginResponse> response = controller.getMe(1L, "Bearer token");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(resp);
        assertThat(response.getBody().getLogin()).isEqualTo("testUser");
    }

    @Test
    void getMe_notFound() {
        when(jwtDecoder.decode("token")).thenReturn(jwtOf("99"));
        when(authService.findById(99L)).thenThrow(new IllegalArgumentException("ERROR: Usuario no encontrado"));

        assertThatThrownBy(() -> controller.getMe(99L, "Bearer token"))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.NOT_FOUND);
    }

    @Test
    void getMe_withoutToken_throwsUnauthorized() {
        assertThatThrownBy(() -> controller.getMe(1L, null))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.UNAUTHORIZED);
    }

    @Test
    void getMe_withOtherUserToken_throwsForbidden() {
        when(jwtDecoder.decode("token")).thenReturn(jwtOf("2"));

        assertThatThrownBy(() -> controller.getMe(1L, "Bearer token"))
                .isInstanceOf(ResponseStatusException.class)
                .hasFieldOrPropertyWithValue("statusCode", HttpStatus.FORBIDDEN);
    }

    private UsuarioAuth usuario(Long id, String login) {
        UsuarioAuth usuario = new UsuarioAuth();
        usuario.setUserId(id);
        usuario.setLogin(login);
        usuario.setActivo((byte) 1);
        return usuario;
    }

    private Jwt jwtOf(String subject) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject(subject)
                .build();
    }
}
