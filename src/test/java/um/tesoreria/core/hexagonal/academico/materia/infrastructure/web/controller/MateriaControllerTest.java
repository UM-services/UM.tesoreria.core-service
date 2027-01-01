package um.tesoreria.core.hexagonal.academico.materia.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.academico.materia.application.service.MateriaService;
import um.tesoreria.core.hexagonal.academico.materia.domain.model.Materia;
import um.tesoreria.core.hexagonal.academico.materia.infrastructure.web.mapper.MateriaDtoMapper;

import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(MateriaController.class)
@Import(MateriaDtoMapper.class)
class MateriaControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private MateriaService service;

    @Test
    void findAllByFacultadConRutaCanonica() {
        when(service.findAllByFacultadId(1)).thenReturn(List.of());

        mockMvc.get().uri("/materia/facultad/1")
                .assertThat().hasStatusOk();
    }

    @Test
    void findAllByFacultadConAliasLegacyDeGestion() {
        when(service.findAllByFacultadId(1)).thenReturn(List.of());

        mockMvc.get().uri("/materia/1")
                .assertThat().hasStatusOk();
    }

    @Test
    void findByUniqueDevuelveElContratoDeMateria() {
        when(service.findByUnique(1, 2, "MAT01")).thenReturn(Materia.builder()
                .uniqueId(7L).facultadId(1).planId(2).materiaId("MAT01").nombre("Análisis")
                .optativa((byte) 1).virtual(2).dias(3).periodoId(4).especial((byte) 0)
                .taller((byte) 1).materiaIdReal("REAL").curso(5).build());

        mockMvc.get().uri("/api/tesoreria/core/materia/unique/1/2/MAT01")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.materiaId").isEqualTo("MAT01");
    }
}
