package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.service;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CargoTipo;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoHaberes;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.out.CatalogoHaberesPort;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratadoCatalogoServiceTest {

    @Mock
    private CatalogoHaberesPort catalogoHaberesPort;

    @InjectMocks
    private ContratadoCatalogoService service;

    @Test
    void cargosDelegaEnElPuerto() {
        List<CargoTipo> cargos = List.of(CargoTipo.builder().cargoTipoId(1).nombre("Titular").build());
        when(catalogoHaberesPort.cargos()).thenReturn(cargos);

        assertThat(service.cargos()).isEqualTo(cargos);
    }

    @Test
    void cursosDelegaLaFacultadYSede() {
        List<CursoHaberes> cursos = List.of(CursoHaberes.builder().cursoId(10L).nombre("Curso").build());
        when(catalogoHaberesPort.cursos(1, 2)).thenReturn(cursos);

        assertThat(service.cursos(1, 2)).isEqualTo(cursos);
    }

    @Test
    void buscarCursosNormalizaLasPalabras() {
        List<CursoHaberes> cursos = List.of(CursoHaberes.builder().cursoId(10L).nombre("Curso").build());
        when(catalogoHaberesPort.buscarCursos(1, 2, List.of("analisis", "matematico"))).thenReturn(cursos);

        assertThat(service.buscarCursos(1, 2, List.of(" analisis ", "  ", "matematico"))).isEqualTo(cursos);

        verify(catalogoHaberesPort).buscarCursos(1, 2, List.of("analisis", "matematico"));
        verifyNoMoreInteractions(catalogoHaberesPort);
    }

    @Test
    void sinPalabrasListaElCatalogoCompleto() {
        List<CursoHaberes> cursos = List.of(CursoHaberes.builder().cursoId(10L).nombre("Curso").build());
        when(catalogoHaberesPort.cursos(1, 2)).thenReturn(cursos);

        assertThat(service.buscarCursos(1, 2, List.of(" ", ""))).isEqualTo(cursos);
        assertThat(service.buscarCursos(1, 2, null)).isEqualTo(cursos);

        verify(catalogoHaberesPort, org.mockito.Mockito.times(2)).cursos(1, 2);
        verifyNoMoreInteractions(catalogoHaberesPort);
    }

}
