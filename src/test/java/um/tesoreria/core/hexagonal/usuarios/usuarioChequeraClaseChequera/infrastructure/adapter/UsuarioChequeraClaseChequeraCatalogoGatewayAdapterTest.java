package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.model.ClaseChequera;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.ports.in.GetAllClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.ports.in.GetClaseChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioChequeraClaseChequeraCatalogoGatewayAdapterTest {

    @Mock private GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    @Mock private GetClaseChequeraByIdUseCase getClaseChequeraByIdUseCase;
    @Mock private GetAllClaseChequeraUseCase getAllClaseChequeraUseCase;

    @InjectMocks
    private UsuarioChequeraClaseChequeraCatalogoGatewayAdapter adapter;

    @Test
    void mapsUsuarioYClasesChequera() {
        var clase = ClaseChequera.builder().claseChequeraId(20).nombre("Planilla").build();
        when(getUsuarioByIdUseCase.getUsuarioById(5L)).thenReturn(Optional.of(Usuario.builder().userId(5L).build()));
        when(getClaseChequeraByIdUseCase.getClaseChequeraById(20)).thenReturn(Optional.of(clase));
        when(getAllClaseChequeraUseCase.getAllClaseChequera()).thenReturn(List.of(clase));

        assertThat(adapter.existsUsuario(5L)).isTrue();
        assertThat(adapter.findClaseChequera(20).orElseThrow().getNombre()).isEqualTo("Planilla");
        assertThat(adapter.findAllClasesChequera()).extracting("nombre").containsExactly("Planilla");
    }
}
