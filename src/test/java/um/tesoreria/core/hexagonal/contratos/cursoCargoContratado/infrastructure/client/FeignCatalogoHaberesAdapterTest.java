package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.client;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import feign.FeignException;
import um.tesoreria.core.client.haberes.core.CargoTipoClient;
import um.tesoreria.core.client.haberes.core.CursoClient;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.exception.CatalogoNoDisponibleException;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CargoTipo;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoHaberes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeignCatalogoHaberesAdapterTest {

    @Mock
    private CargoTipoClient cargoTipoClient;

    @Mock
    private CursoClient cursoClient;

    @InjectMocks
    private FeignCatalogoHaberesAdapter adapter;

    @Test
    void devuelveLosCargosDeHaberes() {
        List<CargoTipo> cargos = List.of(CargoTipo.builder().cargoTipoId(1).nombre("Titular").build());
        when(cargoTipoClient.findAll()).thenReturn(cargos);

        assertThat(adapter.cargos()).isEqualTo(cargos);
    }

    @Test
    void traduceElRechazoDeHaberesEnCatalogoNoDisponible() {
        when(cargoTipoClient.findAll()).thenThrow(mock(FeignException.class));

        assertThatThrownBy(adapter::cargos)
                .isInstanceOf(CatalogoNoDisponibleException.class)
                .hasMessageContaining("catálogos de cursos");
    }

    @Test
    void traduceElRechazoAlBuscarCursos() {
        when(cursoClient.findAllByGeograficaAndConditions(List.of("ana"), 1, 2))
                .thenThrow(mock(FeignException.class));

        assertThatThrownBy(() -> adapter.buscarCursos(1, 2, List.of("ana")))
                .isInstanceOf(CatalogoNoDisponibleException.class);
    }

    @Test
    void devuelveLosCursosDeHaberes() {
        List<CursoHaberes> cursos = List.of(CursoHaberes.builder().cursoId(10L).nombre("Curso").build());
        when(cursoClient.findAllByFacultadIdAndGeograficaId(1, 2)).thenReturn(cursos);

        assertThat(adapter.cursos(1, 2)).isEqualTo(cursos);
    }

}
