package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.controller;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.exception.CatalogoNoDisponibleException;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.service.ContratadoCatalogoService;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CargoTipo;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoHaberes;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.mapper.ContratadoCatalogoDtoMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(ContratadoCatalogoController.class)
@Import(ContratadoCatalogoDtoMapper.class)
class ContratadoCatalogoControllerTest {

    private static final String BASE = "/api/tesoreria/core/contratado/catalogo";
    private static final String CURSOS = BASE + "/curso/1/2";

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private ContratadoCatalogoService service;

    private CargoTipo cargo() {
        return CargoTipo.builder().cargoTipoId(1).aCargo((byte) 0).nombre("Titular").precedencia(1).build();
    }

    private CursoHaberes curso() {
        return CursoHaberes.builder()
                .cursoId(10L)
                .nombre("Análisis Matemático")
                .facultadId(1)
                .geograficaId(2)
                .anual((byte) 1)
                .semestre1((byte) 1)
                .semestre2((byte) 0)
                .build();
    }

    @Test
    void cargosDevuelveElCatalogo() {
        when(service.cargos()).thenReturn(List.of(cargo()));

        assertThat(mockMvc.get().uri(BASE + "/cargotipo"))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].cargoTipoId").isEqualTo(1);
        assertThat(mockMvc.get().uri(BASE + "/cargotipo"))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].nombre").isEqualTo("Titular");
    }

    @Test
    void cursosDevuelveElCatalogoDeLaFacultadYSede() {
        when(service.cursos(1, 2)).thenReturn(List.of(curso()));

        assertThat(mockMvc.get().uri(CURSOS))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].cursoId").isEqualTo(10);
        assertThat(mockMvc.get().uri(CURSOS))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].nombre").isEqualTo("Análisis Matemático");
    }

    @Test
    void buscarCursosDelegaLasPalabras() {
        when(service.buscarCursos(eq(1), eq(2), eq(List.of("analisis")))).thenReturn(List.of(curso()));

        assertThat(mockMvc.post().uri(CURSOS + "/buscar")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[\"analisis\"]"))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].cursoId").isEqualTo(10);

        verify(service).buscarCursos(1, 2, List.of("analisis"));
    }

    @Test
    void unCatalogoNoDisponibleResponde503ConDetalle() {
        when(service.cargos()).thenThrow(
                new CatalogoNoDisponibleException("No se pudieron cargar los catálogos de cursos.", null));

        assertThat(mockMvc.get().uri(BASE + "/cargotipo"))
                .hasStatus(HttpStatus.SERVICE_UNAVAILABLE)
                .bodyJson().extractingPath("$.detail")
                .isEqualTo("No se pudieron cargar los catálogos de cursos.");
    }

}
