package um.tesoreria.core.hexagonal.auth.infrastructure.web.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuth;
import um.tesoreria.core.configuration.security.JwtTokenService;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthDtoMapperTest {

    @Mock
    private GetGeograficaByIdUseCase getGeograficaByIdUseCase;

    @Mock
    private JwtTokenService jwtTokenService;

    @InjectMocks
    private AuthDtoMapper mapper;

    @Test
    void toResponse_whenDomainIsNull_returnsNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    void toResponse_mapsAllFields() {
        var geografica = new Geografica();
        geografica.setGeograficaId(7);
        geografica.setNombre("Sede Centro");
        when(getGeograficaByIdUseCase.getGeograficaById(7)).thenReturn(Optional.of(geografica));

        var usuario = new UsuarioAuth();
        usuario.setUserId(1L);
        usuario.setLogin("daniel");
        usuario.setNombre("Daniel");
        usuario.setGeograficaId(7);
        usuario.setImprimeChequera((byte) 1);
        usuario.setNumeroOpManual((byte) 0);
        usuario.setHabilitaOpEliminacion((byte) 1);
        usuario.setEliminaChequera((byte) 0);
        usuario.setModificaChequera((byte) 1);
        usuario.setAdministrador((byte) 1);
        usuario.setUsuarioExterno((byte) 1);

        when(jwtTokenService.generate(any())).thenReturn(
                new JwtTokenService.LoginToken("jwt", null, null));

        var response = mapper.toResponse(usuario);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isNotBlank();
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getLogin()).isEqualTo("daniel");
        assertThat(response.getNombre()).isEqualTo("Daniel");
        assertThat(response.getGeograficaId()).isEqualTo(7);
        assertThat(response.getSede()).isEqualTo("Sede Centro");
        assertThat(response.getImprimeChequera()).isEqualTo((byte) 1);
        assertThat(response.getNumeroOpManual()).isEqualTo((byte) 0);
        assertThat(response.getHabilitaOpEliminacion()).isEqualTo((byte) 1);
        assertThat(response.getEliminaChequera()).isEqualTo((byte) 0);
        assertThat(response.getModificaChequera()).isEqualTo((byte) 1);
        assertThat(response.getAdministrador()).isEqualTo((byte) 1);
        assertThat(response.getUsuarioExterno()).isEqualTo((byte) 1);
    }

    @Test
    void toResponse_whenGeograficaNotFound_usesFallbackSede() {
        when(getGeograficaByIdUseCase.getGeograficaById(7)).thenReturn(Optional.empty());

        var usuario = new UsuarioAuth();
        usuario.setUserId(1L);
        usuario.setGeograficaId(7);

        when(jwtTokenService.generate(any())).thenReturn(
                new JwtTokenService.LoginToken("jwt", null, null));

        var response = mapper.toResponse(usuario);

        assertThat(response).isNotNull();
        assertThat(response.getGeograficaId()).isEqualTo(7);
        assertThat(response.getSede()).isEqualTo("Sede no encontrada");
    }

    @Test
    void toResponse_whenGeograficaIdIsNull_usesFallbackSede() {
        var usuario = new UsuarioAuth();
        usuario.setUserId(1L);

        when(jwtTokenService.generate(any())).thenReturn(
                new JwtTokenService.LoginToken("jwt", null, null));

        var response = mapper.toResponse(usuario);

        assertThat(response).isNotNull();
        assertThat(response.getGeograficaId()).isNull();
        assertThat(response.getSede()).isEqualTo("Sede no encontrada");
    }

}
