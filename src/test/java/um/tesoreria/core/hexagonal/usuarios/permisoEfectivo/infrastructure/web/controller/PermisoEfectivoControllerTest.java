package um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.application.exception.PermisoEfectivoException;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.application.service.PermisoEfectivoService;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.domain.model.PermisoEfectivo;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.infrastructure.web.dto.PermisoEfectivoResponse;
import um.tesoreria.core.hexagonal.usuarios.permisoEfectivo.infrastructure.web.mapper.PermisoEfectivoDtoMapper;

import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(PermisoEfectivoController.class)
class PermisoEfectivoControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private PermisoEfectivoService service;

    @MockitoBean
    private PermisoEfectivoDtoMapper dtoMapper;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void getPermisosEfectivos_self_returnsBundle() {
        var domain = PermisoEfectivo.builder().userId(1L).permisos(List.of("chequeras.imprimir")).build();
        var response = PermisoEfectivoResponse.builder().userId(1L).permisos(List.of("chequeras.imprimir")).build();
        when(jwtDecoder.decode("token")).thenReturn(org.springframework.security.oauth2.jwt.Jwt
                .withTokenValue("token").header("alg", "none").subject("1").build());
        when(service.getPermisosEfectivos(1L)).thenReturn(domain);
        when(dtoMapper.toResponse(domain)).thenReturn(response);

        mockMvc.get().uri("/api/tesoreria/core/permisoEfectivo/usuario/1")
                .header(HttpHeaders.AUTHORIZATION, "Bearer token")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.permisos[0]").isEqualTo("chequeras.imprimir");
    }

    @Test
    void getPermisosEfectivos_otherUser_returns403() {
        when(jwtDecoder.decode("token")).thenReturn(org.springframework.security.oauth2.jwt.Jwt
                .withTokenValue("token").header("alg", "none").subject("2").build());

        mockMvc.get().uri("/api/tesoreria/core/permisoEfectivo/usuario/1")
                .header(HttpHeaders.AUTHORIZATION, "Bearer token")
                .assertThat().hasStatus(403);
    }

    @Test
    void getPermisosEfectivos_admin_returnsOtherUserBundle() {
        var domain = PermisoEfectivo.builder().userId(1L).permisos(List.of("chequeras.imprimir")).build();
        var response = PermisoEfectivoResponse.builder().userId(1L).permisos(List.of("chequeras.imprimir")).build();
        when(jwtDecoder.decode("token")).thenReturn(org.springframework.security.oauth2.jwt.Jwt
                .withTokenValue("token").header("alg", "none").subject("9")
                .claim("roles", List.of("ADMIN_TESORERIA")).build());
        when(service.getPermisosEfectivos(1L)).thenReturn(domain);
        when(dtoMapper.toResponse(domain)).thenReturn(response);

        mockMvc.get().uri("/api/tesoreria/core/permisoEfectivo/usuario/1")
                .header(HttpHeaders.AUTHORIZATION, "Bearer token")
                .assertThat().hasStatusOk();
    }

    @Test
    void getPermisosEfectivos_withoutToken_returns401() {
        mockMvc.get().uri("/api/tesoreria/core/permisoEfectivo/usuario/1")
                .assertThat().hasStatus(401);
    }

    @Test
    void getPermisosEfectivos_whenUsuarioMissing_returns404() {
        when(jwtDecoder.decode("token")).thenReturn(org.springframework.security.oauth2.jwt.Jwt
                .withTokenValue("token").header("alg", "none").subject("99").build());
        when(service.getPermisosEfectivos(99L)).thenThrow(new PermisoEfectivoException("no existe"));

        mockMvc.get().uri("/api/tesoreria/core/permisoEfectivo/usuario/99")
                .header(HttpHeaders.AUTHORIZATION, "Bearer token")
                .assertThat().hasStatus(404);
    }
}
