package um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelCalculo;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelCalculoSemestre;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.TipoArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.ports.in.CalcularArancelUseCase;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ArancelCalculoControllerTest {

    @Mock
    private CalcularArancelUseCase useCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ArancelCalculoController(useCase)).build();
    }

    @Test
    void devuelveElCalculoPorSemestre() throws Exception {
        when(useCase.calcular(any())).thenReturn(ArancelCalculo.builder()
                .semestre1(ArancelCalculoSemestre.builder()
                        .curso(1).cantidad(6).cursa(3).limite(3).tipo(TipoArancel.COMPLETO).build())
                .semestre2(ArancelCalculoSemestre.builder()
                        .curso(1).cantidad(5).cursa(2).limite(3).tipo(TipoArancel.PARCIAL).build())
                .advertencias(List.of())
                .build());

        mockMvc.perform(post("/api/tesoreria/core/arancel/calculo")
                        .contentType("application/json")
                        .content("""
                                {"facultadId":5,"tipoChequeraId":101,"chequeraSerieId":1}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.semestre1.tipo").value("COMPLETO"))
                .andExpect(jsonPath("$.semestre2.tipo").value("PARCIAL"))
                .andExpect(jsonPath("$.destinoCuotas.semestre1").value("1-2"))
                .andExpect(jsonPath("$.destinoCuotas.semestre2").value("3-4"));
    }

    @Test
    void devuelveElCalculoPorAlumnoEnLote() throws Exception {
        when(useCase.calcularAlumno(any(), any(), any(), any(), any())).thenReturn(ArancelCalculo.builder()
                .semestre1(ArancelCalculoSemestre.builder()
                        .curso(1).cantidad(6).cursa(3).limite(3).tipo(TipoArancel.COMPLETO).build())
                .semestre2(ArancelCalculoSemestre.builder()
                        .curso(1).cantidad(5).cursa(2).limite(3).tipo(TipoArancel.PARCIAL).build())
                .advertencias(List.of())
                .build());

        mockMvc.perform(post("/api/tesoreria/core/arancel/calculo/lote")
                        .contentType("application/json")
                        .content("""
                                {"anioAcademico":2027,"responsableAcademicaId":8,"ubicacionId":2,
                                 "alumnos":[{"alumno":101,"persona":205530,"documento":"48396723","planVersion":215}]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].alumno").value(101))
                .andExpect(jsonPath("$[0].semestre1.tipo").value("COMPLETO"))
                .andExpect(jsonPath("$[0].semestre2.tipo").value("PARCIAL"));
    }
}
