package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadesFiltradasUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.DomicilioFacultad;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DomicilioFacultadGatewayAdapterTest {

    @Mock
    private GetFacultadesFiltradasUseCase getFacultadesFiltradasUseCase;

    @InjectMocks
    private DomicilioFacultadGatewayAdapter adapter;

    @Test
    void mapeaIdYApiserverDeLasFacultadesFiltradas() {
        when(getFacultadesFiltradasUseCase.getFacultadesFiltradas()).thenReturn(List.of(
                Facultad.builder().facultadId(15).apiserver("servidor1").build(),
                Facultad.builder().facultadId(2).apiserver("servidor2").build()));

        assertThat(adapter.findFacultades()).containsExactly(
                new DomicilioFacultad(15, "servidor1"),
                new DomicilioFacultad(2, "servidor2"));
    }

}
