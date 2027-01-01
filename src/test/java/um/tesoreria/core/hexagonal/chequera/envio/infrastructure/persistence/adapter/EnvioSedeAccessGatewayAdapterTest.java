package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnvioSedeAccessGatewayAdapterTest {

    @Mock
    private SedeAccessValidator sedeAccessValidator;

    @InjectMocks
    private EnvioSedeAccessGatewayAdapter adapter;

    @Test
    void validaChequeraYDevuelveElLoginDelUsuario() {
        Usuario usuario = Usuario.builder().login("vtorre").build();
        when(sedeAccessValidator.validarChequera(64L, 15, 400, 1567L)).thenReturn(usuario);

        String login = adapter.validarChequeraYObtenerLogin(64L, 15, 400, 1567L);

        assertThat(login).isEqualTo("vtorre");
        verify(sedeAccessValidator).validarChequera(64L, 15, 400, 1567L);
    }
}
