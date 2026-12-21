package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioChequeraFacultadCatalogoGatewayAdapterTest {

    @Mock private GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    @Mock private GetFacultadByIdUseCase getFacultadByIdUseCase;
    @Mock private GetAllFacultadesUseCase getAllFacultadesUseCase;

    @InjectMocks
    private UsuarioChequeraFacultadCatalogoGatewayAdapter adapter;

    @Test
    void mapsUsuarioYFacultades() {
        var facultad = Facultad.builder().facultadId(20).nombre("Ingeniería").build();
        when(getUsuarioByIdUseCase.getUsuarioById(5L)).thenReturn(Optional.of(
                Usuario.builder().userId(5L).login("ana").nombre("Ana").build()));
        when(getFacultadByIdUseCase.getById(20)).thenReturn(Optional.of(facultad));
        when(getAllFacultadesUseCase.getAll()).thenReturn(List.of(facultad));

        assertThat(adapter.findUsuario(5L).orElseThrow().getLogin()).isEqualTo("ana");
        assertThat(adapter.findFacultad(20).orElseThrow().getNombre()).isEqualTo("Ingeniería");
        assertThat(adapter.findAllFacultades()).extracting("nombre").containsExactly("Ingeniería");
    }
}
