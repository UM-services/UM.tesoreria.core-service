package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioChequeraGeograficaCatalogoGatewayAdapterTest {

    @Mock private GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    @Mock private GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    @Mock private GetAllGeograficasUseCase getAllGeograficasUseCase;

    @InjectMocks
    private UsuarioChequeraGeograficaCatalogoGatewayAdapter adapter;

    @Test
    void mapsUsuarioYGeograficas() {
        when(getUsuarioByIdUseCase.getUsuarioById(5L)).thenReturn(Optional.of(Usuario.builder().userId(5L).build()));
        when(getGeograficaByIdUseCase.getGeograficaById(20)).thenReturn(Optional.of(
                new Geografica(20, "Sede Norte", (byte) 0)));
        when(getAllGeograficasUseCase.getAllGeograficas()).thenReturn(List.of(
                new Geografica(20, "Sede Norte", (byte) 0)));

        assertThat(adapter.existsUsuario(5L)).isTrue();
        assertThat(adapter.findGeografica(20).orElseThrow().getNombre()).isEqualTo("Sede Norte");
        assertThat(adapter.findAllGeograficas()).extracting("nombre").containsExactly("Sede Norte");
    }
}
